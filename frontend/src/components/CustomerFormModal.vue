<script setup lang="ts">
import { computed, reactive, watch } from "vue";
import type { Customer, CustomerPayload } from "../types/customer";

interface Props {
  open: boolean;
  customer: Customer | null;
  submitting: boolean;
  errorMessage: string;
}

const props = defineProps<Props>();

const emit = defineEmits<{
  close: [];
  submit: [payload: CustomerPayload];
}>();

const form = reactive<CustomerPayload>({
  name: "",
  phone: "",
  email: "",
  company: "",
  level: "A",
  remark: ""
});

const title = computed(() => (props.customer ? "编辑客户" : "新增客户"));

watch(
  () => props.customer,
  (customer) => {
    form.name = customer?.name ?? "";
    form.phone = customer?.phone ?? "";
    form.email = customer?.email ?? "";
    form.company = customer?.company ?? "";
    form.level = customer?.level ?? "A";
    form.remark = customer?.remark ?? "";
  },
  { immediate: true }
);

function handleSubmit() {
  emit("submit", { ...form });
}
</script>

<template>
  <div v-if="open" class="modal-mask" @click.self="emit('close')">
    <div class="modal-card">
      <div class="modal-header">
        <div>
          <p class="modal-eyebrow">Customer Workspace</p>
          <h2>{{ title }}</h2>
        </div>
        <button class="ghost-button" type="button" @click="emit('close')">关闭</button>
      </div>

      <div v-if="errorMessage" class="alert">{{ errorMessage }}</div>

      <form class="form-grid" @submit.prevent="handleSubmit">
        <label>
          <span>客户姓名</span>
          <input v-model.trim="form.name" placeholder="请输入客户姓名" required />
        </label>

        <label>
          <span>手机号</span>
          <input v-model.trim="form.phone" placeholder="请输入11位手机号" required />
        </label>

        <label>
          <span>邮箱</span>
          <input v-model.trim="form.email" placeholder="请输入邮箱" required />
        </label>

        <label>
          <span>所属公司</span>
          <input v-model.trim="form.company" placeholder="请输入公司名称" required />
        </label>

        <label>
          <span>客户等级</span>
          <select v-model="form.level">
            <option value="VIP">VIP</option>
            <option value="A">A</option>
            <option value="B">B</option>
            <option value="C">C</option>
          </select>
        </label>

        <label class="full-span">
          <span>备注</span>
          <textarea v-model.trim="form.remark" rows="4" placeholder="补充客户特点、沟通情况或跟进备注" required />
        </label>

        <div class="modal-actions full-span">
          <button class="ghost-button" type="button" @click="emit('close')">取消</button>
          <button class="primary-button" type="submit" :disabled="submitting">
            {{ submitting ? '提交中...' : '保存客户信息' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>
