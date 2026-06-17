<template>
  <div class="home">
    <header class="home-header">
      <h1>AI智能体</h1>
      <p>选择要使用的应用</p>
    </header>
    <div class="app-grid">
      <router-link to="/manus" class="app-card">
        <span class="app-icon">🤖</span>
        <h2>AI 超级智能体</h2>
        <p>多步骤任务执行，实时流式对话</p>
      </router-link>
    </div>
  </div>
</template>

<style scoped>
.home {
  min-height: 100vh;
  padding: 48px 24px;
  background: linear-gradient(160deg, #f0f4ff, #eef2ff 50%, #f8fafc);
}
.home-header {
  text-align: center;
  margin-bottom: 48px;
}
.home-header h1 {
  margin: 0 0 8px;
  font-size: 2rem;
  color: #1e1b4b;
}
.home-header p {
  margin: 0;
  color: #64748b;
}
.app-grid {
  max-width: 400px;
  margin: 0 auto;
}
.app-card {
  display: block;
  padding: 32px 28px;
  border-radius: 16px;
  text-decoration: none;
  color: inherit;
  background: #fff;
  border-top: 4px solid #6366f1;
  box-shadow: 0 4px 24px rgba(15, 23, 42, 0.08);
  transition: transform 0.2s, box-shadow 0.2s;
}
.app-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(15, 23, 42, 0.12);
}
.app-icon {
  font-size: 2.5rem;
  display: block;
  margin-bottom: 12px;
}
.app-card h2 {
  margin: 0 0 8px;
  font-size: 1.25rem;
}
.app-card p {
  margin: 0;
  font-size: 0.9rem;
  color: #64748b;
  line-height: 1.5;
}
</style>
