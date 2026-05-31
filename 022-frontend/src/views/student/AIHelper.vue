<template>
  <div class="ai-helper">
    <div class="page-header">
      <h2>AI 学习助手</h2>
    </div>

    <div class="ai-header-card">
      <div class="ai-avatar">
        <Cpu style="width: 48px; height: 48px;" />
      </div>
      <div class="ai-header-info">
        <h3>AI 学习助手</h3>
        <p>有什么可以帮助您的？</p>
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

    <div class="chat-section">
      <div class="messages" ref="messagesContainer">
        <div class="system-message">
          <ChatLineRound style="width: 16px; height: 16px;" />
          <span>您好！我是自习室AI助手，请问有什么可以帮助您的？</span>
        </div>

        <div
          v-for="(message, index) in messages"
          :key="index"
          :class="['message-item', message.isUser ? 'user' : 'ai']"
        >
          <div class="message-avatar">
            <UserFilled v-if="message.isUser" />
            <Cpu v-else />
          </div>
          <div class="message-content">{{ message.content }}</div>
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
          placeholder="输入您的问题..."
          @keyup.enter="handleSendMessage"
          clearable
          :disabled="loading"
        />
        <el-button type="primary" @click="handleSendMessage" :disabled="!inputMessage.trim() || loading">
          发送
        </el-button>
      </div>
    </div>

    <el-dialog v-model="showTips" title="学习小贴士" width="480px">
      <div class="tips-content">
        <div v-for="(tip, index) in studyTips" :key="index" class="tip-item">
          <span class="tip-number">{{ index + 1 }}</span>
          <span>{{ tip }}</span>
        </div>
        <el-empty v-if="studyTips.length === 0" description="暂无数据" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { Cpu, ChatLineRound, UserFilled, Help, Lightning, Calendar, Document } from '@element-plus/icons-vue'
import { sendMessage as aiSendMessage, getFeatures, getStudyTips } from '@/api/ai'
import { ElMessage } from 'element-plus'

const messages = ref([])
const inputMessage = ref('')
const loading = ref(false)
const features = ref([])
const showTips = ref(false)
const studyTips = ref([])
const messagesContainer = ref(null)

const iconMap = {
  'help-circle': Help,
  'lightbulb': Lightning,
  'calendar': Calendar,
  'file-text': Document
}

const getIcon = (iconName) => iconMap[iconName] || Help

const scrollToBottom = () => {
  nextTick(() => {
    const el = messagesContainer.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

const loadFeatures = async () => {
  try {
    const res = await getFeatures()
    features.value = res.data || []
  } catch (error) {
    console.error('加载功能列表失败:', error)
  }
}

const handleSendMessage = async () => {
  const text = inputMessage.value.trim()
  if (!text || loading.value) return

  inputMessage.value = ''
  messages.value.push({ content: text, isUser: true })
  scrollToBottom()
  loading.value = true

  try {
    const res = await aiSendMessage({ message: text })
    const reply = res.data
    messages.value.push({
      content: reply?.reply || '抱歉，我暂时无法回答这个问题。',
      isUser: false
    })
  } catch (error) {
    messages.value.push({
      content: '发送失败，请稍后重试。',
      isUser: false
    })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const handleFeatureClick = (feature) => {
  if (feature.title === '学习建议') {
    loadStudyTips()
  } else {
    inputMessage.value = feature.title
    handleSendMessage()
  }
}

const loadStudyTips = async () => {
  try {
    const res = await getStudyTips()
    studyTips.value = res.data?.tips || []
    showTips.value = true
  } catch (error) {
    ElMessage.error('获取学习建议失败')
  }
}

onMounted(() => loadFeatures())
</script>

<style lang="scss" scoped>
.ai-helper {
  .ai-header-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
      h3 {
        margin: 0 0 8px;
        font-size: 22px;
        font-weight: 600;
      }
      p {
        margin: 0;
        opacity: 0.85;
        font-size: 15px;
      }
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
        border-color: #667eea;
        color: #667eea;
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
      }

      .feature-icon {
        width: 28px;
        height: 28px;
      }

      span {
        font-size: 13px;
        font-weight: 500;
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

          .message-avatar {
            background: #667eea;
            color: #fff;
          }

          .message-content {
            background: #667eea;
            color: #fff;
            border-radius: 14px 14px 4px 14px;
          }
        }

        &.ai {
          .message-avatar {
            background: #e8eaed;
            color: #666;
          }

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
          background: #667eea;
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

  .tips-content {
    .tip-item {
      display: flex;
      align-items: flex-start;
      gap: 12px;
      padding: 12px 0;
      border-bottom: 1px dashed #ebeef5;

      &:last-child { border-bottom: none; }

      .tip-number {
        width: 24px;
        height: 24px;
        background: #667eea;
        color: #fff;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 12px;
        font-weight: 600;
        flex-shrink: 0;
      }

      span:last-child {
        flex: 1;
        font-size: 14px;
        color: #606266;
        line-height: 1.6;
      }
    }
  }
}

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}
</style>
