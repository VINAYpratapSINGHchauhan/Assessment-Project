<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../../services/api";
import type { Assignment, Submission } from "../../types";

export default defineComponent({
  data() {
    return {
      rows: [] as Assignment[],
      submissions: [] as Submission[],
      drafts: {} as Record<number, string>,
      error: "",
      busy: null as number | null,
      loading: true,
    };
  },
  mounted() {
    this.load();
  },
  methods: {
    existing(id: number) {
      return this.submissions.find((s) => s.assignment.id === id);
    },
    past(a: Assignment) {
      return new Date(a.dueDate).getTime() <= Date.now();
    },
    async load() {
      this.loading = true;
      try {
        this.rows = await api<Assignment[]>("/assignments");
        this.submissions = await api<Submission[]>(
          "/submissions/my-submissions",
        );
        for (const a of this.rows)
          this.drafts[a.id] = this.existing(a.id)?.submissionText || "";
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.loading = false;
      }
    },
    async submit(a: Assignment) {
      if (this.busy !== null) return;
      this.busy = a.id;
      this.error = "";
      try {
        await api("/submissions", "POST", {
          assignment: { id: a.id },
          submissionText: this.drafts[a.id],
        });
        await this.load();
        this.$toast.add({
          severity: "success",
          summary: "Submission saved",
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
  <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">Assignments</h1>
  <p class="text-sm text-slate-500 mt-2 leading-relaxed">
    Submit text or links before your assignment deadline.
  </p>
  <Message class="mt-3" v-if="error" severity="error">{{ error }}</Message>
  <Skeleton v-if="loading" height="100px" class="my-4" />
  <p v-else-if="!rows.length">No assignments available.</p>
  <section
    v-for="a in rows"
    :key="a.id"
    class="rounded-xl border border-slate-200 bg-white p-5 sm:p-6 shadow-sm my-5 min-w-0"
  >
    <header class="flex flex-wrap items-start justify-between gap-3">
      <div>
        <span
          class="inline-block rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700"
          >{{ a.course.courseName }}</span
        >
        <h2 class="mt-3 text-lg font-semibold">{{ a.title }}</h2>
      </div>
      <span
        class="inline-block rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700"
        >{{ existing(a.id) ? "Submitted" : past(a) ? "Closed" : "Open" }}</span
      >
    </header>
    <p>{{ a.description }}</p>
    <p class="text-sm text-slate-500 mt-2 leading-relaxed">
      Due {{ a.dueDate }} · {{ a.maxMarks }} marks
    </p>
    <form @submit.prevent="submit(a)">
      <div
        class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
      >
        <label>Submission text or link</label>
        <Textarea
          v-model="drafts[a.id]"
          :disabled="past(a)"
          required
          fluid
          rows="3"
        />
      </div>
      <div class="mt-3 flex flex-wrap gap-2">
        <Button
          type="submit"
          :label="existing(a.id) ? 'Update submission' : 'Submit assignment'"
          :disabled="past(a)"
          :loading="busy === a.id"
        />
      </div>
    </form>
    <div
      v-if="existing(a.id)"
      class="mt-4 border-t border-slate-200 py-4 whitespace-pre-wrap break-words"
    >
      <strong
        >Marks: {{ existing(a.id)?.marks ?? "Not evaluated" }} /
        {{ a.maxMarks }}</strong
      >
      <p>{{ existing(a.id)?.feedback || "No feedback yet." }}</p>
    </div>
  </section>
  </section>
</template>
