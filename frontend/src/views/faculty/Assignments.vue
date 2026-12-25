<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../../services/api";
import DataGrid from "../../components/DataGrid.vue";
import type { Assignment, Course } from "../../types";

export default defineComponent({
  components: { DataGrid },
  data() {
    return {
      rows: [] as Assignment[],
      courses: [] as Course[],
      error: "",
      busy: false,
      loading: true,
      form: {
        id: null as number | null,
        title: "",
        description: "",
        courseId: "" as number | "",
        dueDate: "",
        maxMarks: 100,
      },
    };
  },
  mounted() {
    this.load();
  },
  methods: {
    reset() {
      this.form = {
        id: null,
        title: "",
        description: "",
        courseId: "",
        dueDate: "",
        maxMarks: 100,
      };
    },
    async load() {
      this.loading = true;
      try {
        this.rows = await api<Assignment[]>("/assignments");
        this.courses = await api<Course[]>("/courses/my-courses");
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.loading = false;
      }
    },
    edit(row: Assignment) {
      this.form = {
        id: row.id,
        title: row.title,
        description: row.description || "",
        courseId: row.course.id,
        dueDate: row.dueDate.slice(0, 16),
        maxMarks: row.maxMarks,
      };
      window.scrollTo({ top: 0, behavior: "smooth" });
    },
    async save() {
      if (this.busy) return;
      if (
        !this.form.courseId ||
        !this.form.dueDate ||
        this.form.maxMarks == null ||
        String(this.form.maxMarks).trim() === ""
      ) {
        this.error = "Course, due date and maximum marks are required.";
        return;
      }
      this.busy = true;
      this.error = "";
      try {
        await api(
          "/assignments" + (this.form.id ? "/" + this.form.id : ""),
          this.form.id ? "PUT" : "POST",
          {
            title: this.form.title,
            description: this.form.description,
            dueDate: this.form.dueDate,
            maxMarks: Number(this.form.maxMarks),
            course: { id: Number(this.form.courseId) },
          },
        );
        this.reset();
        await this.load();
        this.$toast.add({
          severity: "success",
          summary: "Assignment saved",
          life: 2500,
        });
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.busy = false;
      }
    },
    async remove(id: number) {
      if (!confirm("Delete assignment?")) return;
      try {
        await api("/assignments/" + id, "DELETE");
        await this.load();
      } catch (e) {
        this.error = (e as Error).message;
      }
    },
  },
});
</script>
<template>
  <section>
    <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">Assignments</h1>
    <p class="text-sm text-slate-500 mt-2 leading-relaxed">
      Create and manage work for your courses.
    </p>
    <Message class="mt-3" v-if="error" severity="error">{{ error }}</Message>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 sm:p-6 shadow-sm my-5 min-w-0"
    >
      <h2 class="mb-4 text-lg font-semibold">
        {{ form.id ? "Edit assignment" : "New assignment" }}
      </h2>
      <form @submit.prevent="save">
        <div class="my-4 grid gap-4 sm:grid-cols-2">
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label>Title</label>
            <InputText v-model="form.title" required maxlength="150" />
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label>Course</label>
            <select
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-400"
              v-model="form.courseId"
              required
            >
              <option value="">Select course</option>
              <option v-for="c in courses" :value="c.id" :key="c.id">
                {{ c.courseName }}
              </option>
            </select>
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label>Due date</label>
            <input
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-400"
              type="datetime-local"
              v-model="form.dueDate"
              required
            />
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label>Maximum marks</label>
            <input
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-400"
              type="number"
              min="0"
              max="9999.99"
              step=".01"
              v-model="form.maxMarks"
              required
            />
          </div>
        </div>
        <div
          class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
        >
          <label>Description</label>
          <Textarea v-model="form.description" fluid rows="3" />
        </div>
        <div class="mt-3 flex flex-wrap gap-2">
          <Button
            type="submit"
            :label="form.id ? 'Save changes' : 'Create assignment'"
            :loading="busy"
          />
          <Button
            v-if="form.id"
            label="Cancel"
            severity="secondary"
            @click="reset"
          />
        </div>
      </form>
    </section>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 sm:p-6 shadow-sm my-5 min-w-0"
    >
      <h2 class="mb-4 text-lg font-semibold">Assignment list</h2>
      <Skeleton v-if="loading" height="100px" class="my-4" />
      <DataGrid
        v-else
        :rows="rows"
        :columns="[
          { key: 'title', label: 'Assignment' },
          { key: 'course.courseName', label: 'Course' },
          { key: 'dueDate', label: 'Due date' },
          { key: 'maxMarks', label: 'Max marks' },
        ]"
      >
        <template #actions="{ row }">
          <div class="mt-3 flex flex-wrap gap-2">
            <Button label="Edit" outlined @click="edit(row)" />
            <Button
              label="Delete"
              severity="danger"
              outlined
              @click="remove(row.id)"
            />
          </div>
        </template>
      </DataGrid>
    </section>
  </section>
</template>
