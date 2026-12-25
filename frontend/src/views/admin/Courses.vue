<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../../services/api";
import DataGrid from "../../components/DataGrid.vue";
import type { Course, Department, User } from "../../types";

export default defineComponent({
  components: { DataGrid },
  data() {
    return {
      rows: [] as Course[],
      form: {
        courseName: "",
        courseCode: "",
        description: "",
        credits: null as number | null,
        semester: 1,
        department: null as number | null,
        faculty: null as number | null,
      },
      error: "",
      loading: true,
      saving: false,
      editingId: null as number | null,
      departments: [] as Department[],
      faculty: [] as User[],
      columns: [
        { key: "courseName", label: "Course" },
        { key: "courseCode", label: "Code" },
        { key: "department.name", label: "Department" },
        { key: "faculty.name", label: "Faculty" },
        { key: "semester", label: "Semester" },
        { key: "credits", label: "Credits" },
      ],
    };
  },
  mounted() {
    this.load();
  },
  methods: {
    async load() {
      this.loading = true;
      this.error = "";
      try {
        this.rows = await api<Course[]>("/courses");
        this.departments = await api<Department[]>("/departments");
        this.faculty = (await api<User[]>("/users")).filter(
          (u) => u.role === "FACULTY",
        );
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.loading = false;
      }
    },
    reset() {
      this.form = {
        courseName: "",
        courseCode: "",
        description: "",
        credits: null as number | null,
        semester: 1,
        department: null as number | null,
        faculty: null as number | null,
      };
      this.editingId = null;
    },
    edit(row: Course) {
      this.editingId = row.id;
      this.form = {
        courseName: row.courseName,
        courseCode: row.courseCode || "",
        description: row.description || "",
        credits: row.credits,
        semester: row.semester,
        department: row.department.id,
        faculty: row.faculty.id,
      };
      window.scrollTo({ top: 0, behavior: "smooth" });
    },
    async save() {
      if (this.saving) return;
      if (!this.form.department || !this.form.faculty) {
        this.error = "Select a department and faculty.";
        return;
      }
      this.error = "";
      this.saving = true;
      try {
        await api(
          "/courses" + (this.editingId ? "/" + this.editingId : ""),
          this.editingId ? "PUT" : "POST",
          {
            ...this.form,
            courseCode: this.form.courseCode.trim() || null,
            credits:
              this.form.credits == null || String(this.form.credits) === ""
                ? null
                : Number(this.form.credits),
            department: { id: this.form.department },
            faculty: { id: this.form.faculty },
          },
        );
        this.$toast.add({
          severity: "success",
          summary: "Record saved",
          life: 2500,
        });
        this.reset();
        await this.load();
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.saving = false;
      }
    },
    async remove(row: Course) {
      if (!confirm("Delete this course?")) return;
      try {
        await api("/courses/" + row.id, "DELETE");
        await this.load();
      } catch (e) {
        this.error = (e as Error).message;
      }
    },
  },
});
</script>

<template>
  <div>
    <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">Courses</h1>
    <p class="mt-2 text-slate-500">Add and update courses</p>
    <Message v-if="error" severity="error" class="mt-4">{{ error }}</Message>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm my-5"
    >
      <h2 class="mb-4 text-lg font-semibold">
        {{ editingId ? "Edit course" : "Add course" }}
      </h2>
      <form @submit.prevent="save">
        <div class="grid gap-4 md:grid-cols-2">
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="courseName">Course name</label
            ><InputText
              id="courseName"
              maxlength="150"
              v-model="form.courseName"
              type="text"
              required
              fluid
            />
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="courseCode">Course code</label
            ><InputText
              id="courseCode"
              maxlength="30"
              v-model="form.courseCode"
              type="text"
              fluid
            />
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="description">Description</label
            ><InputText
              id="description"
              v-model="form.description"
              type="text"
              fluid
            />
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="credits">Credits</label
            ><input
              id="credits"
              v-model.number="form.credits"
              type="number"
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:border-indigo-500 focus:outline-none"
              min="0"
            />
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="semester">Semester</label
            ><input
              id="semester"
              v-model.number="form.semester"
              type="number"
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:border-indigo-500 focus:outline-none"
              min="1"
              required
            />
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="department">Department</label
            ><select
              id="department"
              v-model="form.department"
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:border-indigo-500 focus:outline-none"
              required
            >
              <option :value="null">Select department</option>
              <option
                v-for="item in departments"
                :key="item.id"
                :value="item.id"
              >
                {{ item.name }}
              </option>
            </select>
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="faculty">Faculty</label
            ><select
              id="faculty"
              v-model="form.faculty"
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:border-indigo-500 focus:outline-none"
              required
            >
              <option :value="null">Select faculty</option>
              <option v-for="item in faculty" :key="item.id" :value="item.id">
                {{ item.name }}
              </option>
            </select>
          </div>
        </div>
        <div class="mt-5 flex flex-wrap gap-2">
          <Button
            type="submit"
            :label="editingId ? 'Save changes' : 'Add course'"
            :loading="saving"
          /><Button
            v-if="editingId"
            label="Cancel"
            severity="secondary"
            outlined
            type="button"
            @click="reset"
          />
        </div>
      </form>
    </section>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm my-5"
    >
      <h2 class="mb-4 text-lg font-semibold">Courses list</h2>
      <Skeleton v-if="loading" height="140px" />
      <DataGrid v-else :rows="rows" :columns="columns">
        <template #actions="{ row }"
          ><div class="flex flex-wrap gap-2">
            <Button
              label="Edit"
              outlined
              size="small"
              @click="edit(row)"
            /><Button
              label="Delete"
              severity="danger"
              outlined
              size="small"
              @click="remove(row)"
            /></div
        ></template>
      </DataGrid>
    </section>
  </div>
</template>
