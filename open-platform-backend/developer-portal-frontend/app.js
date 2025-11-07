// 开发者控制台前端代码
const API_BASE = 'http://localhost:9000/admin';
let currentDeveloper = null;

// 初始化
document.addEventListener('DOMContentLoaded', () => {
    initTabs();
    initForms();
    checkLoginStatus();
});

// 标签页切换
function initTabs() {
    const tabs = document.querySelectorAll('.tab');
    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            const targetTab = tab.dataset.tab;
            
            // 更新标签页状态
            tabs.forEach(t => t.classList.remove('active'));
            tab.classList.add('active');
            
            // 更新内容
            document.querySelectorAll('.tab-content').forEach(content => {
                content.classList.remove('active');
            });
            document.getElementById(targetTab).classList.add('active');
        });
    });
}

// 初始化表单
function initForms() {
    // 登录表单
    document.getElementById('loginForm').addEventListener('submit', handleLogin);
    
    // 注册表单
    document.getElementById('registerForm').addEventListener('submit', handleRegister);
    
    // 创建应用按钮
    document.getElementById('createAppBtn').addEventListener('click', () => {
        document.getElementById('createAppModal').classList.add('active');
    });
    
    // 关闭模态框
    document.getElementById('closeModalBtn').addEventListener('click', () => {
        document.getElementById('createAppModal').classList.remove('active');
    });
    
    // 创建应用表单
    document.getElementById('createAppForm').addEventListener('submit', handleCreateApp);
    
    // 退出登录
    document.getElementById('logoutBtn').addEventListener('click', handleLogout);
}

// 处理登录
async function handleLogin(e) {
    e.preventDefault();
    const formData = new FormData(e.target);
    
    try {
        const response = await fetch(`${API_BASE}/developers/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                username: formData.get('username'),
                password: formData.get('password')
            })
        });
        
        const data = await response.json();
        
        if (data.success) {
            currentDeveloper = data;
            localStorage.setItem('developer', JSON.stringify(data));
            showDashboard();
            loadApplications();
        } else {
            alert(data.message || '登录失败');
        }
    } catch (error) {
        console.error('Login error:', error);
        alert('登录失败，请稍后重试');
    }
}

// 处理注册
async function handleRegister(e) {
    e.preventDefault();
    const formData = new FormData(e.target);
    
    try {
        const response = await fetch(`${API_BASE}/developers/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                username: formData.get('username'),
                email: formData.get('email'),
                password: formData.get('password'),
                companyName: formData.get('companyName')
            })
        });
        
        const data = await response.json();
        
        if (data.success) {
            alert('注册成功！请登录');
            // 切换到登录标签
            document.querySelector('.tab[data-tab="login"]').click();
            e.target.reset();
        } else {
            alert(data.message || '注册失败');
        }
    } catch (error) {
        console.error('Register error:', error);
        alert('注册失败，请稍后重试');
    }
}

// 处理创建应用
async function handleCreateApp(e) {
    e.preventDefault();
    const formData = new FormData(e.target);
    
    try {
        const response = await fetch(`${API_BASE}/applications`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                developerId: currentDeveloper.developerId,
                appName: formData.get('appName'),
                appDescription: formData.get('appDescription'),
                appType: formData.get('appType')
            })
        });
        
        const data = await response.json();
        
        if (data.success) {
            alert('应用创建成功！');
            document.getElementById('createAppModal').classList.remove('active');
            e.target.reset();
            loadApplications();
        } else {
            alert(data.message || '创建失败');
        }
    } catch (error) {
        console.error('Create app error:', error);
        alert('创建失败，请稍后重试');
    }
}

// 加载应用列表
async function loadApplications() {
    try {
        const response = await fetch(`${API_BASE}/applications/developer/${currentDeveloper.developerId}`);
        const data = await response.json();
        
        const appList = document.getElementById('appList');
        
        if (data.applications && data.applications.length > 0) {
            appList.innerHTML = data.applications.map(app => `
                <div class="app-item">
                    <div class="app-info">
                        <h3>${app.appName}</h3>
                        <p>${app.appDescription || '暂无描述'}</p>
                        <p>类型: ${app.appType} | 状态: <span class="badge badge-success">${app.status}</span></p>
                        <p>创建时间: ${new Date(app.createdAt).toLocaleString('zh-CN')}</p>
                    </div>
                    <div class="app-actions">
                        <button class="btn btn-primary btn-small" onclick="viewApiKeys(${app.id})">查看 API Keys</button>
                    </div>
                </div>
            `).join('');
        } else {
            appList.innerHTML = '<p style="color: #666;">暂无应用，点击上方按钮创建第一个应用</p>';
        }
    } catch (error) {
        console.error('Load applications error:', error);
    }
}

// 查看 API Keys
async function viewApiKeys(appId) {
    try {
        const response = await fetch(`${API_BASE}/api-keys/application/${appId}`);
        const data = await response.json();
        
        let content = `
            <h2>API Keys</h2>
            <button class="btn btn-primary btn-small" onclick="generateApiKey(${appId})">生成新 API Key</button>
            <div style="margin-top: 1rem;">
        `;
        
        if (data.apiKeys && data.apiKeys.length > 0) {
            content += data.apiKeys.map(key => `
                <div class="key-item">
                    <div class="key-info">
                        <h3>API Key: ${key.apiKey}</h3>
                        <p>速率限制: ${key.rateLimit}/分钟 | 每日配额: ${key.dailyQuota}</p>
                        <p>今日已用: ${key.dailyUsage} | 剩余: ${key.dailyRemaining}</p>
                        <p>状态: <span class="badge ${key.status === 'ACTIVE' ? 'badge-success' : 'badge-danger'}">${key.status}</span></p>
                    </div>
                    <div class="key-actions">
                        ${key.status === 'ACTIVE' ? `<button class="btn btn-danger btn-small" onclick="revokeApiKey(${key.id})">吊销</button>` : ''}
                    </div>
                </div>
            `).join('');
        } else {
            content += '<p style="color: #666;">暂无 API Key</p>';
        }
        
        content += '</div>';
        
        // 显示在模态框中
        showModal(content);
    } catch (error) {
        console.error('Load API keys error:', error);
    }
}

// 生成 API Key
async function generateApiKey(appId) {
    try {
        const response = await fetch(`${API_BASE}/api-keys/generate/${appId}`, {
            method: 'POST'
        });
        
        const data = await response.json();
        
        if (data.success) {
            alert(`API Key 生成成功！\n\nAPI Key: ${data.apiKey}\nAPI Secret: ${data.apiSecret}\n\n请妥善保管，Secret 将不会再次显示！`);
            viewApiKeys(appId);
        } else {
            alert(data.message || '生成失败');
        }
    } catch (error) {
        console.error('Generate API key error:', error);
        alert('生成失败，请稍后重试');
    }
}

// 吊销 API Key
async function revokeApiKey(keyId) {
    if (!confirm('确定要吊销此 API Key 吗？此操作不可撤销！')) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE}/api-keys/${keyId}/revoke`, {
            method: 'PUT'
        });
        
        const data = await response.json();
        
        if (data.success) {
            alert('API Key 已吊销');
            location.reload();
        } else {
            alert(data.message || '吊销失败');
        }
    } catch (error) {
        console.error('Revoke API key error:', error);
        alert('吊销失败，请稍后重试');
    }
}

// 显示模态框
function showModal(content) {
    const modal = document.createElement('div');
    modal.className = 'modal active';
    modal.innerHTML = `
        <div class="modal-content">
            ${content}
            <button class="btn btn-secondary" onclick="this.closest('.modal').remove()">关闭</button>
        </div>
    `;
    document.body.appendChild(modal);
}

// 检查登录状态
function checkLoginStatus() {
    const savedDeveloper = localStorage.getItem('developer');
    if (savedDeveloper) {
        currentDeveloper = JSON.parse(savedDeveloper);
        showDashboard();
        loadApplications();
    }
}

// 显示控制台
function showDashboard() {
    document.getElementById('authSection').style.display = 'none';
    document.getElementById('dashboard').classList.add('active');
    document.getElementById('logoutBtn').style.display = 'block';
}

// 退出登录
function handleLogout() {
    currentDeveloper = null;
    localStorage.removeItem('developer');
    document.getElementById('authSection').style.display = 'block';
    document.getElementById('dashboard').classList.remove('active');
    document.getElementById('logoutBtn').style.display = 'none';
}
