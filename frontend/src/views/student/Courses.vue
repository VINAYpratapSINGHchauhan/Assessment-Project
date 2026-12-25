<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../../services/api";
import type { Course } from "../../types";

export default defineComponent({
  data() {
    return {
      rows: [] as Course[],
      error: "",
      loading: true,
    };
  },
  mounted() {
    this.load();
  },
  methods: {
    async load() {
      try {
        this.rows = await api<Course[]>("/courses/my-courses");
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.loading = false;
      }
    },
  },
});
</script>
<template>
  <section>
    <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">My Courses</h1>
    <p class="text-sm text-slate-500 mt-2 leading-relaxed">
      Your enrolled courses and faculty.
    </p>
    <Message class="mt-3" v-if="error" severity="error">{{ error }}</Message>
    <Skeleton v-if="loading" height="100px" class="my-4" />
    <p v-else-if="!rows.length">No enrolled courses.</p>
    <div class="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
      <div
        v-for="c in rows"
        :key="c.id"
        class="rounded-xl border border-slate-200 bg-white p-5 sm:p-6 shadow-sm my-5 min-w-0"
      >
        <span
          class="inline-block rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700"
          >{{ c.courseCode || "Course" }}</span
        >
        <h2 class="mt-3 text-lg font-semibold">{{ c.courseName }}</h2>
        <p>{{ c.description }}</p>
        <p class="text-sm text-slate-500 mt-2 leading-relaxed">
          {{ c.faculty.name }} · {{ c.department.name }}
        </p>
        <p>Semester {{ c.semester }} · {{ c.credits ?? "—" }} credits</p>
      </div>
    </div>
  </section>
</template>
