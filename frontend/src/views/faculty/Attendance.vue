<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../../services/api";
import { today } from "../../utils/date";
import DataGrid from "../../components/DataGrid.vue";
import type { Course, Enrollment, Attendance } from "../../types";

export default defineComponent({
  components: { DataGrid },
  data() {
    return {
      courses: [] as Course[],
      enrollments: [] as Enrollment[],
      records: [] as Attendance[],
      selected: "" as number | "",
      date: today(),
      statuses: {} as Record<number, string>,
      error: "",
      busy: false,
      loading: false,
    };
  },
  mounted() {
    this.loadCourses();
  },
  computed: {
    pending(): Enrollment[] {
      return this.enrollments.filter((e) => !this.recorded(e.id));
    },
  },
  methods: {
    recorded(enrollmentId: number) {
      return this.records.find(
        (r) =>
          r.enrollment.id === enrollmentId && r.attendanceDate === this.date,
      );
    },
    async loadCourses() {
      try {
        this.courses = await api<Course[]>("/courses/my-courses");
      } catch (e) {
        this.error = (e as Error).message;
      }
    },
    async load() {
      this.error = "";
      this.records = [];
      this.enrollments = [];
      this.statuses = {};
      if (!this.selected) return;
      this.loading = true;
      try {
        const enrollments = await api<Enrollment[]>("/enrollments");
        this.enrollments = enrollments.filter(
          (e) => e.course.id === Number(this.selected) && e.status === "ACTIVE",
        );
        this.records = await api<Attendance[]>(
          "/attendance/course/" + this.selected,
        );
        for (const e of this.enrollments)
          this.statuses[e.id] = this.recorded(e.id)?.status ?? "PRESENT";
      } catch (e) {
        this.enrollments = [];
        this.error = (e as Error).message;
      } finally {
        this.loading = false;
      }
    },
    async mark() {
      if (this.busy || this.loading || !this.date || !this.pending.length)
        return;
      this.busy = true;
      this.error = "";
      try {
        await api(
          "/attendance",
          "POST",
          this.pending.map((e) => ({
            enrollment: { id: e.id },
            attendanceDate: this.date,
            status: this.statuses[e.id],
          })),
        );
        await this.load();
        this.$toast.add({
          severity: "success",
          summary: "Attendance saved",
          life: 2500,
        });
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.busy = false;
      }
    },
  },
});
</script>
<template>
  <section>
    <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">Attendance</h1>
    <p class="text-sm text-slate-500 mt-2 leading-relaxed">
      Mark daily attendance for your assigned courses.
    </p>
    <Message class="mt-3" v-if="error" severity="error">{{ error }}</Message>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 sm:p-6 shadow-sm my-5 min-w-0"
    >
      <form @submit.prevent="mark">
        <div class="my-4 grid gap-4 sm:grid-cols-2">
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label>Course</label>
            <select
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-400"
              v-model="selected"
              :disabled="loading || busy"
              required
              @change="load"
            >
              <option value="">Select course</option>
              <option v-for="c in courses" :key="c.id" :value="c.id">
                {{ c.courseName }}
              </option>
            </select>
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label>Date</label>
            <input
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-400"
              type="date"
              v-model="date"
              :disabled="loading || busy"
              required
              @change="load"
            />
          </div>
        </div>
        <Skeleton v-if="loading" height="100px" class="my-4" />
        <div v-if="enrollments.length" class="overflow-x-auto my-4">
          <table class="w-full text-left text-sm">
            <thead>
              <tr>
                <th class="bg-slate-100 p-3 font-semibold text-slate-600">
                  Student
                </th>
                <th class="bg-slate-100 p-3 font-semibold text-slate-600">
                  Status
                </th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="e in enrollments" :key="e.id">
                <td class="border-b border-slate-100 p-3">
                  {{ e.student.name }}
                </td>
                <td class="border-b border-slate-100 p-3">
                  <select
                    class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-400"
                    v-model="statuses[e.id]"
                    :disabled="!!recorded(e.id) || busy"
                  >
                    <option>PRESENT</option>
                    <option>ABSENT</option>
                    <option>LATE</option>
                  </select>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <p v-else class="text-sm text-slate-500 mt-2 leading-relaxed">
          Select a course with active enrollments.
        </p>
        <p
          v-if="enrollments.length && !pending.length"
          class="my-3 text-sm text-slate-500"
        >
          Attendance is already saved for this date.
        </p>
        <Button
          type="submit"
          label="Save attendance"
          :disabled="loading || !date || !pending.length"
          :loading="busy"
        />
      </form>
    </section>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 sm:p-6 shadow-sm my-5 min-w-0"
    >
      <h2 class="mb-4 text-lg font-semibold">Attendance records</h2>
      <DataGrid
        :rows="records"
        :columns="[
          { key: 'enrollment.student.name', label: 'Student' },
          { key: 'attendanceDate', label: 'Date' },
          { key: 'status', label: 'Status' },
        ]"
      />
    </section>
  </section>
</template>
