<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../../services/api";
import type { Assignment, Submission } from "../../types";

export default defineComponent({
  data() {
    return {
      assignments: [] as Assignment[],
      rows: [] as Submission[],
      selected: "" as number | "",
      error: "",
      loading: false,
      busy: null as number | null,
    };
  },
  mounted() {
    this.loadAssignments();
  },
  methods: {
    async loadAssignments() {
      try {
        this.assignments = await api<Assignment[]>("/assignments");
      } catch (e) {
        this.error = (e as Error).message;
      }
    },
    async load() {
      if (!this.selected) {
        this.rows = [];
        return;
      }
      this.loading = true;
      try {
        this.rows = await api<Submission[]>(
          "/submissions/assignment/" + this.selected,
        );
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.loading = false;
      }
    },
    async evaluate(row: Submission) {
      if (this.busy !== null) return;
      if (row.marks == null || String(row.marks).trim() === "") {
        this.error = "Enter marks before saving the evaluation.";
        return;
      }
      this.busy = row.id;
      this.error = "";
      try {
        await api("/submissions/" + row.id + "/evaluate", "PATCH", {
          marks: Number(row.marks),
          feedback: row.feedback,
        });
        await this.load();
        this.$toast.add({
          severity: "success",
          summary: "Evaluation saved",
          life: 2500,
        });
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.busy = null;
      }
    },
  },
});
</script>
<template>
  <section>
    <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">Submissions</h1>
    <p class="text-sm text-slate-500 mt-2 leading-relaxed">
      Review student work and provide marks and feedback.
    </p>
    <Message class="mt-3" v-if="error" severity="error">{{ error }}</Message>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 sm:p-6 shadow-sm my-5 min-w-0"
    >
      <div
        class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
      >
        <label>Assignment</label>
        <select
          class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-400"
          v-model="selected"
          @change="load"
        >
          <option value="">Select assignment</option>
          <option v-for="a in assignments" :key="a.id" :value="a.id">
            {{ a.title }} · {{ a.course.courseName }}
          </option>
        </select>
      </div>
      <Skeleton v-if="loading" height="100px" class="my-4" />
      <p
        v-else-if="!rows.length"
        class="text-sm text-slate-500 mt-2 leading-relaxed"
      >
        No submissions to review.
      </p>
      <article
        v-for="r in rows"
        :key="r.id"
        class="mt-4 border-t border-slate-200 py-4 whitespace-pre-wrap break-words"
      >
        <h3 class="text-lg font-semibold mt-3">{{ r.student.name }}</h3>
        <p>{{ r.submissionText }}</p>
        <p class="text-sm text-slate-500 mt-2 leading-relaxed">
          Submitted {{ r.submittedAt }}
        </p>
        <form @submit.prevent="evaluate(r)">
          <div class="my-4 grid gap-4 sm:grid-cols-2">
            <div
              class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
            >
              <label>Marks out of {{ r.assignment.maxMarks }}</label>
              <input
                class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-400"
                v-model="r.marks"
                type="number"
                min="0"
                :max="r.assignment.maxMarks"
                step=".01"
                required
              />
            </div>
            <div
              class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
            >
              <label>Feedback</label>
              <Textarea v-model="r.feedback" fluid rows="3" />
            </div>
          </div>
          <Button
            type="submit"
            label="Save evaluation"
            :loading="busy === r.id"
          />
        </form>
      </article>
    </section>
  </section>
</template>
