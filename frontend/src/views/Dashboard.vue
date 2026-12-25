<script lang="ts">
import { defineComponent } from "vue";
import { useAuth } from "../stores/auth";
import { api } from "../services/api";
import Chart from "primevue/chart";
import FacultyAnnouncements from "../components/FacultyAnnouncements.vue";

export default defineComponent({
  components: { Chart, FacultyAnnouncements },
  data() {
    return {
      auth: useAuth(),
      stats: {} as Record<string, number>,
      error: "",
      loading: true,
      attendance: 0,
    };
  },
  computed: {
    title() {
      return this.auth.user
        ? this.auth.user.role[0] + this.auth.user.role.slice(1).toLowerCase()
        : "";
    },
    chartData() {
      return {
        labels: Object.keys(this.stats).map((key) => this.label(key)),
        datasets: [
          {
            data: Object.values(this.stats),
            backgroundColor: "#6366f1",
            borderRadius: 6,
          },
        ],
      };
    },
    chartOptions() {
      return {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: { y: { beginAtZero: true, ticks: { precision: 0 } } },
        animation: window.matchMedia("(prefers-reduced-motion: reduce)").matches
          ? false
          : { duration: 400 },
      };
    },
  },
  mounted() {
    this.load();
  },
  methods: {
    label(key: string) {
      const text = key.replace(/([A-Z])/g, " $1");
      return text.charAt(0).toUpperCase() + text.slice(1);
    },
    async load() {
      this.loading = true;
      this.error = "";
      try {
        const { attendancePercentage, ...stats } = await api<
          Record<string, number>
        >("/dashboard/" + this.auth.user!.role.toLowerCase());
        this.stats = stats;
        this.attendance = attendancePercentage ?? 0;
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
  <div class="space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-3">
      <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">
        {{ title }} Dashboard
      </h1>
      <Button
        label="Refresh"
        icon="pi pi-refresh"
        severity="secondary"
        outlined
        :loading="loading"
        @click="load"
      />
    </div>
    <section
      class="flex items-center justify-between gap-4 rounded-2xl bg-gradient-to-r from-indigo-950 to-indigo-600 p-6 sm:p-8 text-white shadow-sm"
    ></section>
    <Message v-if="error" severity="error">{{ error }}</Message>
    <div
      v-if="loading"
      class="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4"
    >
      <Skeleton v-for="n in 4" :key="n" height="112px" />
    </div>
    <template v-else>
      <div class="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4">
        <article
          v-for="(value, key) in stats"
          :key="key"
          class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm transition-shadow hover:shadow-md"
        >
          <p class="capitalize text-sm font-medium text-slate-500">
            {{ label(key) }}
          </p>
          <p class="mt-3 text-3xl font-bold text-indigo-700 tabular-nums">
            {{ value }}
          </p>
        </article>
      </div>
      <div
        class="grid gap-5"
        :class="auth.user?.role === 'STUDENT' ? 'lg:grid-cols-2' : ''"
      >
        <section
          class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"
        >
          <h2 class="mb-4 text-lg font-semibold">Academic overview</h2>
          <Chart
            type="bar"
            :data="chartData"
            :options="chartOptions"
            class="h-64"
          />
        </section>
        <section
          v-if="auth.user?.role === 'STUDENT'"
          class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"
        >
          <h2 class="text-lg font-semibold">Attendance</h2>
          <p class="my-5 text-4xl font-bold text-indigo-700">
            {{ attendance }}%
          </p>
          <ProgressBar :value="attendance" />
          <RouterLink
            to="/student/attendance"
            class="mt-5 inline-block text-sm font-semibold text-indigo-600 hover:underline"
            >View attendance</RouterLink
          >
        </section>
      </div>
    </template>
    <FacultyAnnouncements v-if="auth.user?.role === 'FACULTY'" />
  </div>
</template>
