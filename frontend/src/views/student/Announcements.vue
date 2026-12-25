<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../../services/api";
import type { Announcement } from "../../types";

export default defineComponent({
  data() {
    return {
      rows: [] as Announcement[],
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
        this.rows = await api<Announcement[]>("/announcements");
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
    <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">Announcements</h1>
    <p class="text-sm text-slate-500 mt-2 leading-relaxed">
      General updates and news from your enrolled courses.
    </p>
    <Message class="mt-3" v-if="error" severity="error">{{ error }}</Message>
    <Skeleton v-if="loading" height="100px" class="my-4" />
    <p v-else-if="!rows.length">No announcements.</p>
    <section
      v-for="a in rows"
      :key="a.id"
      class="rounded-xl border border-slate-200 bg-white p-5 sm:p-6 shadow-sm my-5 min-w-0"
    >
      <span
        class="inline-block rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700"
        >{{ a.course?.courseName || "General" }}</span
      >
      <h2 class="mt-3 text-lg font-semibold">{{ a.title }}</h2>
      <p class="whitespace-pre-wrap break-words text-slate-700 mt-2">
        {{ a.message }}
      </p>
      <p class="text-sm text-slate-500 mt-2 leading-relaxed">
        By {{ a.createdBy.name }}
      </p>
    </section>
  </section>
</template>
