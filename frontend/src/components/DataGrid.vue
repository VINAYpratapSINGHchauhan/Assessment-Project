<script lang="ts">
import { defineComponent, type PropType } from "vue";
import DataTable from "primevue/datatable";
import Column from "primevue/column";
import type { Row } from "../types";

export default defineComponent({
  components: { DataTable, Column },
  props: {
    rows: { type: Array as PropType<Row[]>, required: true },
    columns: {
      type: Array as PropType<{ key: string; label: string }[]>,
      required: true,
    },
  },
  methods: {
    value(row: Row, key: string) {
      let value: any = row;
      for (const part of key.split(".")) value = value?.[part];
      return value == null
        ? "—"
        : typeof value === "boolean"
          ? value
            ? "Yes"
            : "No"
          : String(value);
    },
  },
});
</script>
<template>
  <div class="min-w-0 overflow-x-auto">
    <DataTable
      :value="rows"
      dataKey="id"
      paginator
      :rows="10"
      :rowsPerPageOptions="[5, 10, 25]"
      stripedRows
    >
      <template #empty
        ><div class="py-8 text-center text-slate-500">
          <i class="pi pi-inbox mb-3 text-2xl block" />No records yet.
        </div></template
      >
      <Column
        v-for="col in columns"
        :key="col.key"
        :field="col.key"
        :header="col.label"
        sortable
      >
        <template #body="{ data }">{{ value(data, col.key) }}</template>
      </Column>
      <Column v-if="$slots.actions" header="Actions"
        ><template #body="{ data }"
          ><slot name="actions" :row="data" /></template
      ></Column>
    </DataTable>
  </div>
</template>
