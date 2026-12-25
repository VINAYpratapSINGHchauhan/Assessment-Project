<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../../services/api";
import { today } from "../../utils/date";
import DataGrid from "../../components/DataGrid.vue";
import type { Course, Enrollment, User } from "../../types";

export default defineComponent({
  components: { DataGrid },
  data() {
    return {
      rows: [] as Enrollment[],
      form: {
        student: null as number | null,
        course: null as number | null,
        enrollmentDate: today(),
        status: "ACTIVE",
      },
      error: "",
      loading: true,
      saving: false,
      students: [] as User[],
      courses: [] as Course[],
      columns: [
        { key: "student.name", label: "Student" },
        { key: "course.courseName", label: "Course" },
        { key: "enrollmentDate", label: "Date" },
        { key: "status", label: "Status" },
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
        this.rows = await api<Enrollment[]>("/enrollments");
        this.students = (await api<User[]>("/users")).filter(
          (u) => u.role === "STUDENT",
        );
        this.courses = await api<Course[]>("/courses");
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.loading = false;
      }
    },
    reset() {
      this.form = {
        student: null as number | null,
        course: null as number | null,
        enrollmentDate: today(),
        status: "ACTIVE",
      };
    },
    async save() {
      if (this.saving) return;
      if (
        !this.form.student ||
        !this.form.course ||
        !this.form.enrollmentDate
      ) {
        this.error = "Select a student, course and enrollment date.";
        return;
      }
      this.error = "";
      this.saving = true;
      try {
        await api("/enrollments", "POST", {
          ...this.form,
          student: { id: this.form.student },
          course: { id: this.form.course },
        });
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
    async remove(row: Enrollment) {
      if (!confirm("Delete this enrollment?")) return;
      try {
        await api("/enrollments/" + row.id, "DELETE");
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
    <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">Enrollments</h1>
    <p class="mt-2 text-slate-500">
      Create and view enrollments and maintain academic records.
    </p>
    <Message v-if="error" severity="error" class="mt-4">{{ error }}</Message>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm my-5"
    >
      <h2 class="mb-4 text-lg font-semibold">Add enrollment</h2>
      <form @submit.prevent="save">
        <div class="grid gap-4 md:grid-cols-2">
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="student">Student</label
            ><select
              id="student"
              v-model="form.student"
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:border-indigo-500 focus:outline-none"
              required
            >
              <option :value="null">Select student</option>
              <option v-for="item in students" :key="item.id" :value="item.id">
                {{ item.name }}
              </option>
            </select>
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="course">Course</label
            ><select
              id="course"
              v-model="form.course"
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:border-indigo-500 focus:outline-none"
              required
            >
              <option :value="null">Select course</option>
              <option v-for="item in courses" :key="item.id" :value="item.id">
                {{ item.courseName }}
              </option>
            </select>
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="enrollmentDate">Enrollment date</label
            ><InputText
              id="enrollmentDate"
              v-model="form.enrollmentDate"
              type="date"
              required
              fluid
            />
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="status">Status</label
            ><select
              id="status"
              v-model="form.status"
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:border-indigo-500 focus:outline-none"
              required
            >
              <option>ACTIVE</option>
              <option>DROPPED</option>
            </select>
          </div>
        </div>
        <div class="mt-5 flex flex-wrap gap-2">
          <Button type="submit" label="Add enrollment" :loading="saving" />
        </div>
      </form>
    </section>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm my-5"
    >
      <h2 class="mb-4 text-lg font-semibold">Enrollments list</h2>
      <Skeleton v-if="loading" height="140px" />
      <DataGrid v-else :rows="rows" :columns="columns">
        <template #actions="{ row }"
          ><div class="flex flex-wrap gap-2">
            <Button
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
