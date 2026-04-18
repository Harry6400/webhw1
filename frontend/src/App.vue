<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import CustomerFormModal from "./components/CustomerFormModal.vue";
import { createCustomer, deleteCustomer, fetchCustomers, updateCustomer } from "./services/customerService";
import type { Customer, CustomerPayload } from "./types/customer";

type ViewKey = "dashboard" | "customers" | "insights";
type ThemeMode = "dark" | "light";

const customers = ref<Customer[]>([]);
const loading = ref(false);
const submitting = ref(false);
const keyword = ref("");
const levelFilter = ref("ALL");
const errorMessage = ref("");
const modalOpen = ref(false);
const editingCustomer = ref<Customer | null>(null);
const selectedCustomer = ref<Customer | null>(null);
const detailOpen = ref(false);
const currentView = ref<ViewKey>("dashboard");
const currentPage = ref(1);
const pageSize = 8;
const theme = ref<ThemeMode>("dark");

const customerCount = computed(() => customers.value.length);
const vipCount = computed(() => customers.value.filter((item) => item.level === "VIP").length);
const activeCount = computed(() => customers.value.filter((item) => item.level === "VIP" || item.level === "A").length);
const levelCounts = computed(() => ({
  VIP: customers.value.filter((item) => item.level === "VIP").length,
  A: customers.value.filter((item) => item.level === "A").length,
  B: customers.value.filter((item) => item.level === "B").length,
  C: customers.value.filter((item) => item.level === "C").length
}));

const filteredCustomers = computed(() => {
  if (levelFilter.value === "ALL") {
    return customers.value;
  }
  return customers.value.filter((item) => item.level === levelFilter.value);
});

const totalPages = computed(() => Math.max(1, Math.ceil(filteredCustomers.value.length / pageSize)));
const paginatedCustomers = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  return filteredCustomers.value.slice(start, start + pageSize);
});

const recentCustomers = computed(() =>
  [...customers.value]
    .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
    .slice(0, 5)
);

const topCompanies = computed(() => {
  const counts = new Map<string, number>();
  customers.value.forEach((customer) => {
    counts.set(customer.company, (counts.get(customer.company) ?? 0) + 1);
  });
  return [...counts.entries()]
    .sort((a, b) => b[1] - a[1])
    .slice(0, 6);
});

watch(levelFilter, () => {
  currentPage.value = 1;
});

watch(theme, (value) => {
  document.documentElement.setAttribute("data-theme", value);
  localStorage.setItem("customer-theme", value);
});

async function loadCustomers() {
  loading.value = true;
  errorMessage.value = "";
  try {
    customers.value = await fetchCustomers(keyword.value.trim());
    if (currentPage.value > totalPages.value) {
      currentPage.value = totalPages.value;
    }
  } catch (error) {
    errorMessage.value = resolveError(error, "客户数据加载失败，请检查后端服务是否正常运行。");
  } finally {
    loading.value = false;
  }
}

function openCreate() {
  editingCustomer.value = null;
  errorMessage.value = "";
  modalOpen.value = true;
}

function openEdit(customer: Customer) {
  editingCustomer.value = customer;
  errorMessage.value = "";
  modalOpen.value = true;
}

function openDetails(customer: Customer) {
  selectedCustomer.value = customer;
  detailOpen.value = true;
}

function closeDetails() {
  detailOpen.value = false;
}

function closeModal() {
  modalOpen.value = false;
}

function switchView(view: ViewKey) {
  currentView.value = view;
}

function toggleTheme() {
  theme.value = theme.value === "dark" ? "light" : "dark";
}

function formatDate(value: string) {
  return new Intl.DateTimeFormat("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit"
  }).format(new Date(value));
}

async function submitCustomer(payload: CustomerPayload) {
  submitting.value = true;
  errorMessage.value = "";

  try {
    if (editingCustomer.value) {
      await updateCustomer(editingCustomer.value.id, payload);
    } else {
      await createCustomer(payload);
    }

    closeModal();
    await loadCustomers();
  } catch (error) {
    errorMessage.value = resolveError(error, "保存失败，请稍后重试。");
  } finally {
    submitting.value = false;
  }
}

async function handleDelete(customer: Customer) {
  const confirmed = window.confirm(`确定要删除客户「${customer.name}」吗？`);
  if (!confirmed) {
    return;
  }

  try {
    await deleteCustomer(customer.id);
    if (selectedCustomer.value?.id === customer.id) {
      closeDetails();
    }
    await loadCustomers();
  } catch (error) {
    errorMessage.value = resolveError(error, "删除失败，请稍后重试。");
  }
}

function handleSearch() {
  void loadCustomers();
}

function resetSearch() {
  keyword.value = "";
  levelFilter.value = "ALL";
  currentPage.value = 1;
  void loadCustomers();
}

function goToPage(page: number) {
  if (page < 1 || page > totalPages.value) {
    return;
  }
  currentPage.value = page;
}

function resolveError(error: unknown, fallback: string) {
  if (typeof error === "object" && error !== null && "response" in error) {
    const response = (error as { response?: { data?: unknown } }).response;
    const data = response?.data;

    if (typeof data === "object" && data !== null) {
      if ("message" in data && typeof data.message === "string") {
        return data.message;
      }

      const messages = Object.values(data).filter((item): item is string => typeof item === "string");
      if (messages.length > 0) {
        return messages.join("；");
      }
    }
  }

  return fallback;
}

onMounted(() => {
  const savedTheme = localStorage.getItem("customer-theme");
  if (savedTheme === "light" || savedTheme === "dark") {
    theme.value = savedTheme;
  } else {
    document.documentElement.setAttribute("data-theme", theme.value);
  }
  void loadCustomers();
});
</script>

<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand-block">
        <p class="sidebar-kicker">Customer OS</p>
        <h2>客户管理系统</h2>
        <span class="brand-note">课程展示版</span>
      </div>

      <nav class="nav-list">
        <button class="nav-item" :class="{ active: currentView === 'dashboard' }" @click="switchView('dashboard')">
          <span>总览首页</span>
          <small>关键指标与最近动态</small>
        </button>
        <button class="nav-item" :class="{ active: currentView === 'customers' }" @click="switchView('customers')">
          <span>客户列表</span>
          <small>筛选、分页、查看详情</small>
        </button>
        <button class="nav-item" :class="{ active: currentView === 'insights' }" @click="switchView('insights')">
          <span>数据分析</span>
          <small>等级分布与公司分布</small>
        </button>
      </nav>

      <button class="theme-toggle" type="button" @click="toggleTheme">
        {{ theme === "dark" ? "切换到浅色界面" : "切换到深色界面" }}
      </button>
    </aside>

    <div class="main-area">
      <header class="hero">
        <div class="hero-copy">
          <h1>现代化客户管理系统</h1>
          <p class="subtitle">
            这是一个适合课程作业展示的轻量 CRM 演示系统，除了基础增删改查，还提供总览首页、数据分析、详情侧边抽屉、筛选与分页功能。
          </p>
        </div>

        <div class="hero-panel">
          <div class="hero-stat">
            <span>客户总数</span>
            <strong>{{ customerCount }}</strong>
          </div>
          <div class="hero-stat accent">
            <span>重点客户</span>
            <strong>{{ activeCount }}</strong>
          </div>
        </div>
      </header>

      <main class="workspace">
        <p v-if="errorMessage && !modalOpen" class="alert inline-alert">{{ errorMessage }}</p>

        <template v-if="currentView === 'dashboard'">
          <section class="dashboard-grid">
            <article class="metric-card">
              <p>VIP 客户</p>
              <strong>{{ vipCount }}</strong>
              <span>高优先级客户池</span>
            </article>
            <article class="metric-card teal">
              <p>A 级客户</p>
              <strong>{{ levelCounts.A }}</strong>
              <span>较高转化潜力</span>
            </article>
            <article class="metric-card violet">
              <p>B 级客户</p>
              <strong>{{ levelCounts.B }}</strong>
              <span>需要持续培养</span>
            </article>
            <article class="metric-card orange">
              <p>C 级客户</p>
              <strong>{{ levelCounts.C }}</strong>
              <span>处于初步接触</span>
            </article>
          </section>

          <section class="content-grid">
            <article class="panel-card">
              <div class="panel-head compact">
                <div>
                  <h2>最近新增客户</h2>
                </div>
              </div>
              <div class="timeline-list">
                <button
                  v-for="customer in recentCustomers"
                  :key="customer.id"
                  class="timeline-item"
                  type="button"
                  @click="openDetails(customer)"
                >
                  <div>
                    <strong>{{ customer.name }}</strong>
                    <span>{{ customer.company }}</span>
                  </div>
                  <small>{{ formatDate(customer.createdAt) }}</small>
                </button>
              </div>
            </article>

            <article class="panel-card">
              <div class="panel-head compact">
                <div>
                  <h2>快捷操作</h2>
                </div>
              </div>
              <div class="quick-actions">
                <button class="quick-action primary" type="button" @click="openCreate">新增客户</button>
                <button class="quick-action" type="button" @click="switchView('customers')">进入客户列表</button>
                <button class="quick-action" type="button" @click="switchView('insights')">查看数据分析</button>
              </div>
            </article>
          </section>
        </template>

        <template v-else-if="currentView === 'customers'">
          <section class="toolbar">
            <div class="search-box">
              <input
                v-model.trim="keyword"
                placeholder="搜索客户姓名或公司名称"
                @keyup.enter="handleSearch"
              />
              <select v-model="levelFilter">
                <option value="ALL">全部等级</option>
                <option value="VIP">VIP</option>
                <option value="A">A 级</option>
                <option value="B">B 级</option>
                <option value="C">C 级</option>
              </select>
              <button class="ghost-button" type="button" @click="handleSearch">搜索</button>
              <button class="ghost-button" type="button" @click="resetSearch">重置</button>
            </div>

            <button class="primary-button" type="button" @click="openCreate">新增客户</button>
          </section>

          <section class="table-panel">
            <div class="panel-head">
              <div>
                <p class="panel-kicker">Customer Records</p>
                <h2>客户信息列表</h2>
              </div>
            </div>

            <div v-if="loading" class="empty-state">数据加载中，请稍候...</div>

            <div v-else-if="filteredCustomers.length === 0" class="empty-state">
              当前没有匹配的客户记录，可以调整筛选条件或新增客户。
            </div>

            <div v-else class="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>姓名</th>
                    <th>手机号</th>
                    <th>邮箱</th>
                    <th>公司</th>
                    <th>等级</th>
                    <th>备注</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="customer in paginatedCustomers" :key="customer.id">
                    <td>{{ customer.name }}</td>
                    <td>{{ customer.phone }}</td>
                    <td>{{ customer.email }}</td>
                    <td>{{ customer.company }}</td>
                    <td>
                      <span class="level-badge" :data-level="customer.level">{{ customer.level }}</span>
                    </td>
                    <td class="remark-cell">{{ customer.remark }}</td>
                    <td>
                      <div class="action-group">
                        <button class="table-button neutral" type="button" @click="openDetails(customer)">详情</button>
                        <button class="table-button edit" type="button" @click="openEdit(customer)">编辑</button>
                        <button class="table-button delete" type="button" @click="handleDelete(customer)">删除</button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <div v-if="filteredCustomers.length > 0" class="pagination-bar">
              <span>第 {{ currentPage }} / {{ totalPages }} 页</span>
              <div class="pagination-actions">
                <button class="ghost-button" type="button" :disabled="currentPage === 1" @click="goToPage(currentPage - 1)">
                  上一页
                </button>
                <button class="ghost-button" type="button" :disabled="currentPage === totalPages" @click="goToPage(currentPage + 1)">
                  下一页
                </button>
              </div>
            </div>
          </section>
        </template>

        <template v-else>
          <section class="insight-layout">
            <article class="panel-card">
              <div class="panel-head compact">
                <div>
                  <h2>客户等级分布</h2>
                </div>
              </div>
              <div class="bar-list">
                <div class="bar-row" v-for="(count, label) in levelCounts" :key="label">
                  <div class="bar-meta">
                    <strong>{{ label }}</strong>
                    <span>{{ count }} 位客户</span>
                  </div>
                  <div class="bar-track">
                    <div class="bar-fill" :style="{ width: `${customerCount ? (count / customerCount) * 100 : 0}%` }"></div>
                  </div>
                </div>
              </div>
            </article>

            <article class="panel-card">
              <div class="panel-head compact">
                <div>
                  <h2>公司分布</h2>
                </div>
              </div>
              <ul class="company-list">
                <li v-for="[company, count] in topCompanies" :key="company">
                  <span>{{ company }}</span>
                  <strong>{{ count }}</strong>
                </li>
              </ul>
            </article>
          </section>
        </template>
      </main>
    </div>

    <aside v-if="detailOpen && selectedCustomer" class="detail-drawer">
      <div class="drawer-head">
        <div>
          <p class="panel-kicker">Customer Detail</p>
          <h2>{{ selectedCustomer.name }}</h2>
        </div>
        <button class="ghost-button" type="button" @click="closeDetails">关闭</button>
      </div>

      <div class="detail-grid">
        <div class="detail-item">
          <span>手机号</span>
          <strong>{{ selectedCustomer.phone }}</strong>
        </div>
        <div class="detail-item">
          <span>邮箱</span>
          <strong>{{ selectedCustomer.email }}</strong>
        </div>
        <div class="detail-item">
          <span>所属公司</span>
          <strong>{{ selectedCustomer.company }}</strong>
        </div>
        <div class="detail-item">
          <span>客户等级</span>
          <strong>{{ selectedCustomer.level }}</strong>
        </div>
        <div class="detail-item full">
          <span>备注</span>
          <strong>{{ selectedCustomer.remark }}</strong>
        </div>
        <div class="detail-item">
          <span>创建时间</span>
          <strong>{{ formatDate(selectedCustomer.createdAt) }}</strong>
        </div>
        <div class="detail-item">
          <span>更新时间</span>
          <strong>{{ formatDate(selectedCustomer.updatedAt) }}</strong>
        </div>
      </div>

      <div class="drawer-actions">
        <button class="ghost-button" type="button" @click="openEdit(selectedCustomer)">编辑客户</button>
        <button class="primary-button" type="button" @click="switchView('customers')">回到列表</button>
      </div>
    </aside>

    <CustomerFormModal
      :open="modalOpen"
      :customer="editingCustomer"
      :submitting="submitting"
      :error-message="errorMessage"
      @close="closeModal"
      @submit="submitCustomer"
    />
  </div>
</template>
