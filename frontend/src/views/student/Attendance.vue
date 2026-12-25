<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../../services/api";
import { useAuth } from "../../stores/auth";
import DataGrid from "../../components/DataGrid.vue";
import type { Attendance } from "../../types";

export default defineComponent({
  components: { DataGrid },
  data() {
    return {
      rows: [] as Attendance[],
      summary: {} as Record<string, number>,
      error: "",
      loading: true,
      auth: useAuth(),
    };
  },
  mounted() {
    this.load();
  },
  methods: {
    async load() {
      try {
        const id = this.auth.user!.id;
        this.rows = await api<Attendance[]>("/attendance/student/" + id);
        this.summary = await api<Record<string, number>>(
          "/attendance/summary/" + id,
        );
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
    <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">Attendance</h1>
    <p class="text-sm text-slate-500 mt-2 leading-relaxed">
      Review your attendance summary and daily records.
    </p>
    <Message class="mt-3" v-if="error" severity="error">{{ error }}</Message>
    <Skeleton v-if="loading" height="100px" class="my-4" />
    <div class="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
      <div
        v-for="(v, k) in summary"
        :key="k"
        class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"
      >
        <span class="capitalize text-sm text-slate-500">{{ k }}</span>
        <strong class="block mt-2 text-3xl text-indigo-700">{{ v }}</strong>
      </div>
    </div>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 sm:p-6 shadow-sm my-5 min-w-0"
    >
      <h2 class="mb-4 text-lg font-semibold">Daily records</h2>
      <DataGrid
        :rows="rows"
        :columns="[
          { key: 'enrollment.course.courseName', label: 'Course' },
          { key: 'attendanceDate', label: 'Date' },
          { key: 'status', label: 'Status' },
        ]"
      />
    </section>
  </section>
</template>
