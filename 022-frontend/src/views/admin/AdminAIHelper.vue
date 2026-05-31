<template>
  <div class="admin-ai-helper">
    <div class="page-header">
      <h2>AI 数据助手</h2>
    </div>

    <div class="ai-header-card">
      <div class="ai-avatar">
        <TrendCharts style="width: 48px; height: 48px;" />
      </div>
      <div class="ai-header-info">
        <h3>AI 数据助手</h3>
        <p>智能数据分析与统计助手</p>
      </div>
    </div>

    <div class="features-row">
      <div
        v-for="(feature, index) in features"
        :key="index"
        class="feature-card"
        @click="handleFeatureClick(feature)"
      >
        <component :is="getIcon(feature.icon)" class="feature-icon" />
        <span>{{ feature.title }}</span>
      </div>
    </div>

    <div class="quick-stats" v-if="quickStats.length">
      <h3>快捷统计</h3>
      <div class="stats-grid">
        <div
          v-for="(stat, index) in quickStats"
          :key="index"
          class="stat-card"
          @click="handleStatClick(stat)"
        >
          <div class="stat-icon">
            <component :is="getIcon(stat.icon)" />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>
    </div>

    <div class="chat-section">
      <div class="messages" ref="messagesContainer">
        <div class="system-message">
          <ChatLineRound style="width: 16px; height: 16px;" />
          <span>您好！我是管理员AI助手，请问有什么可以帮助您的？</span>
        </div>

        <div
          v-for="(message, index) in messages"
          :key="index"
          :class="['message-item', message.isUser ? 'user' : 'ai']"
        >
          <div class="message-avatar">
            <UserFilled v-if="message.isUser" />
            <TrendCharts v-else />
          </div>
          <div class="message-content">
            <img v-if="message.type === 'chart'" :src="message.content" alt="统计图表" class="chart-img" />
            <div v-else v-html="formatMessage(message.content)"></div>
          </div>
        </div>

        <div v-if="loading" class="loading-indicator">
          <span class="dot"></span>
          <span class="dot"></span>
          <span class="dot"></span>
        </div>
      </div>

      <div class="input-area">
        <el-input
          v-model="inputMessage"
          placeholder="输入您的统计需求..."
          @keyup.enter="handleSendMessage"
          clearable
          :disabled="loading"
        />
        <el-button type="primary" @click="handleSendMessage" :disabled="!inputMessage.trim() || loading">
          发送
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { TrendCharts, ChatLineRound, UserFilled, User, Calendar, Document, DataAnalysis, DataLine, Refresh, Clock, Histogram, PieChart } from '@element-plus/icons-vue'
import { sendAdminMessage, getAdminFeatures, getQuickStats } from '@/api/ai'

const messages = ref([])
const inputMessage = ref('')
const loading = ref(false)
const features = ref([])
const quickStats = ref([])
const messagesContainer = ref(null)

const iconMap = {
  'users': User,
  'calendar': Calendar,
  'trending-up': Histogram,
  'file-text': Document,
  'pie-chart': PieChart,
  'activity': DataAnalysis,
  'database': DataLine,
  'refresh': Refresh,
  'clock': Clock
}

const getIcon = (iconName) => iconMap[iconName] || DataLine

const formatMessage = (content) => {
  return content
    .replace(/\n/g, '<br/>')
    .replace(/### (.*)/g, '<h3>$1</h3>')
    .replace(/## (.*)/g, '<h2>$1</h2>')
    .replace(/\*\*(.*)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.*)\*/g, '<em>$1</em>')
}

const scrollToBottom = () => {
  nextTick(() => {
    const el = messagesContainer.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

const loadFeatures = async () => {
  try {
    const res = await getAdminFeatures()
    features.value = res.data || []
  } catch (error) {
    console.error('加载功能列表失败:', error)
  }
}

const loadQuickStats = async () => {
  try {
    const res = await getQuickStats()
    quickStats.value = res.data || []
  } catch (error) {
    console.error('加载快捷统计失败:', error)
  }
}

const handleSendMessage = async () => {
  const text = inputMessage.value.trim()
  if (!text || loading.value) return

  inputMessage.value = ''
  messages.value.push({ content: text, isUser: true, type: 'text' })
  scrollToBottom()
  loading.value = true

  try {
    const res = await sendAdminMessage({ message: text })
    const reply = res.data
    messages.value.push({
      content: reply?.reply || '抱歉，我暂时无法回答这个问题。',
      isUser: false,
      type: reply?.type || 'text'
    })
  } catch (error) {
    messages.value.push({
      content: '抱歉，服务器暂时无法响应，请稍后重试。',
      isUser: false,
      type: 'text'
    })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const handleFeatureClick = (feature) => {
  inputMessage.value = feature.description || feature.title
  handleSendMessage()
}

const handleStatClick = (stat) => {
  inputMessage.value = `帮我分析${stat.label}的详细数据`
  handleSendMessage()
}

onMounted(() => {
  loadFeatures()
  loadQuickStats()
})
</script>

<style lang="scss" scoped>
.admin-ai-helper {
  .ai-header-card {
    background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
    color: #fff;
    padding: 28px 32px;
    border-radius: 12px;
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    gap: 20px;

    .ai-avatar {
      width: 80px;
      height: 80px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
    }

    .ai-header-info {
      h3 { margin: 0 0 8px; font-size: 22px; font-weight: 600; }
      p { margin: 0; opacity: 0.85; font-size: 15px; }
    }
  }

  .features-row {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 14px;
    margin-bottom: 20px;

    @media (max-width: 768px) {
      grid-template-columns: repeat(2, 1fr);
    }

    .feature-card {
      background: #fff;
      padding: 22px 16px;
      border-radius: 10px;
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 10px;
      cursor: pointer;
      transition: all 0.25s;
      border: 1px solid #ebeef5;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

      &:hover {
        border-color: #1890ff;
        color: #1890ff;
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(24, 144, 255, 0.15);
      }

      .feature-icon { width: 28px; height: 28px; }
      span { font-size: 13px; font-weight: 500; }
    }
  }

  .quick-stats {
    background: #fff;
    border-radius: 12px;
    padding: 20px 24px;
    margin-bottom: 20px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);

    h3 { font-size: 16px; font-weight: 600; color: #303133; margin: 0 0 16px; }

    .stats-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 14px;

      @media (max-width: 768px) {
        grid-template-columns: repeat(2, 1fr);
      }

      .stat-card {
        display: flex;
        align-items: center;
        gap: 14px;
        padding: 16px;
        background: #fafafa;
        border-radius: 10px;
        cursor: pointer;
        transition: all 0.25s;

        &:hover { background: #e6f7ff; }

        .stat-icon {
          width: 44px;
          height: 44px;
          background: linear-gradient(135deg, #1890ff, #096dd9);
          border-radius: 10px;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #fff;
          flex-shrink: 0;
        }

        .stat-info {
          .stat-value { font-size: 22px; font-weight: 700; color: #303133; margin-bottom: 2px; }
          .stat-label { font-size: 12px; color: #909399; }
        }
      }
    }
  }

  .chat-section {
    background: #fff;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);

    .messages {
      height: 420px;
      overflow-y: auto;
      padding: 20px;

      .system-message {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8px;
        padding: 10px 20px;
        background: #f0f2f5;
        border-radius: 20px;
        margin-bottom: 20px;
        color: #909399;
        font-size: 13px;
      }

      .message-item {
        display: flex;
        margin-bottom: 18px;
        gap: 10px;

        .message-avatar {
          width: 36px;
          height: 36px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
          font-size: 16px;
        }

        &.user {
          flex-direction: row-reverse;

          .message-avatar { background: #1890ff; color: #fff; }
          .message-content {
            background: #1890ff;
            color: #fff;
            border-radius: 14px 14px 4px 14px;
          }
        }

        &.ai {
          .message-avatar { background: #e8eaed; color: #1890ff; }
          .message-content {
            background: #f0f2f5;
            color: #303133;
            border-radius: 14px 14px 14px 4px;
          }
        }

        .message-content {
          max-width: 65%;
          padding: 12px 16px;
          font-size: 14px;
          line-height: 1.6;
          word-break: break-word;

          h2 { font-size: 16px; margin: 6px 0; color: #303133; }
          h3 { font-size: 14px; margin: 4px 0; color: #606266; }
          strong { color: #1890ff; font-weight: 600; }
          em { color: #909399; }

          .chart-img {
            max-width: 100%;
            border-radius: 8px;
          }
        }
      }

      .loading-indicator {
        display: flex;
        justify-content: center;
        gap: 6px;
        padding: 12px;

        .dot {
          width: 7px;
          height: 7px;
          background: #1890ff;
          border-radius: 50%;
          animation: bounce 1.4s infinite ease-in-out both;

          &:nth-child(1) { animation-delay: -0.32s; }
          &:nth-child(2) { animation-delay: -0.16s; }
        }
      }
    }

    .input-area {
      display: flex;
      padding: 14px 20px;
      border-top: 1px solid #ebeef5;
      gap: 10px;

      :deep(.el-input) { flex: 1; }
    }
  }
}

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}
</style>
