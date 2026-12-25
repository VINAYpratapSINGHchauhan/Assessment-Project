<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../services/api";
import { useAuth } from "../stores/auth";
import type { Announcement, Course } from "../types";

export default defineComponent({
  data() {
    return {
      auth: useAuth(),
      rows: [] as Announcement[],
      courses: [] as Course[],
      error: "",
      busy: false,
      form: {
        id: null as number | null,
        title: "",
        message: "",
        courseId: "" as number | "",
      },
    };
  },
  mounted() {
    this.load();
  },
  methods: {
    async load() {
      try {
        this.rows = await api<Announcement[]>("/announcements");
        this.courses = await api<Course[]>("/courses/my-courses");
      } catch (e) {
        this.error = (e as Error).message;
      }
    },
    edit(a: Announcement) {
      this.form = {
        id: a.id,
        title: a.title,
        message: a.message,
        courseId: a.course?.id || "",
      };
    },
    reset() {
      this.form = { id: null, title: "", message: "", courseId: "" };
    },
    async save() {
      if (this.busy) return;
      this.error = "";
      this.busy = true;
      try {
        await api(
          "/announcements" + (this.form.id ? "/" + this.form.id : ""),
          this.form.id ? "PUT" : "POST",
          {
            title: this.form.title,
            message: this.form.message,
            course: this.form.courseId
              ? { id: Number(this.form.courseId) }
              : null,
          },
        );
        this.reset();
        await this.load();
        this.$toast.add({
          severity: "success",
          summary: "Announcement saved",
          life: 2500,
        });
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.busy = false;
      }
    },
    async remove(id: number) {
      if (!confirm("Delete this announcement?")) return;
      try {
        await api("/announcements/" + id, "DELETE");
        await this.load();
      } catch (e) {
        this.error = (e as Error).message;
      }
    },
  },
});
</script>
<template>
  <section
    class="rounded-xl border border-slate-200 bg-white p-5 sm:p-6 shadow-sm my-5 min-w-0"
  >
    <h2 class="mb-4 text-lg font-semibold">Announcements</h2>
    <Message class="mt-3" v-if="error" severity="error">{{ error }}</Message>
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
          <label>Audience</label>
          <select
            class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-400"
            v-model="form.courseId"
          >
            <option value="">General announcement</option>
            <option v-for="c in courses" :key="c.id" :value="c.id">
              {{ c.courseName }}
            </option>
          </select>
        </div>
      </div>
      <div
        class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
      >
        <label>Message</label>
        <Textarea v-model="form.message" required fluid rows="3" />
      </div>
      <div class="mt-3 flex flex-wrap gap-2">
        <Button
          type="submit"
          :label="form.id ? 'Update announcement' : 'Publish announcement'"
          :loading="busy"
        />
        <Button
          v-if="form.id"
          severity="secondary"
          label="Cancel"
          @click="reset"
        />
      </div>
    </form>
    <article
      v-for="a in rows"
      :key="a.id"
      class="mt-4 border-t border-slate-200 py-4 whitespace-pre-wrap break-words"
    >
      <span
        class="inline-block rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700"
        >{{ a.course?.courseName || "General" }}</span
      >
      <h3 class="text-lg font-semibold mt-3">{{ a.title }}</h3>
      <p>{{ a.message }}</p>
      <div
        v-if="a.createdBy?.id === auth.user?.id"
        class="mt-3 flex flex-wrap gap-2"
      >
        <Button label="Edit" outlined @click="edit(a)" />
        <Button
          label="Delete"
          severity="danger"
          outlined
          @click="remove(a.id)"
        />
      </div>
    </article>
  </section>
</template>
