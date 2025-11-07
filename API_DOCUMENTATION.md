# 开放平台 API 文档

## 快速开始

### 1. 获取 API Key

1. 访问开发者控制台: `http://localhost:9000/developer-portal`
2. 注册开发者账号
3. 创建应用
4. 生成 API Key 和 Secret

### 2. 调用 API

所有 API 请求都需要在 HTTP 请求头中携带 API Key：

```bash
curl -H "X-API-Key: your_api_key" \
     https://api.yourplatform.com/api/your-endpoint
```

## 认证方式

### API Key 认证

在请求头中添加：
```
X-API-Key: your_api_key_here
```

### 请求签名（可选，高安全场景）

对于需要更高安全性的场景，可以使用请求签名：

```javascript
const crypto = require('crypto');

function signRequest(apiSecret, timestamp, body) {
    const data = timestamp + JSON.stringify(body);
    return crypto.createHmac('sha256', apiSecret)
                 .update(data)
                 .digest('hex');
}

// 使用示例
const timestamp = Date.now();
const body = { /* 请求数据 */ };
const signature = signRequest(apiSecret, timestamp, body);

// 在请求头中添加
headers: {
    'X-API-Key': apiKey,
    'X-Timestamp': timestamp,
    'X-Signature': signature
}
```

## 限流规则

### 速率限制

- 默认：1000 次/分钟
- 超过限制返回：`429 Too Many Requests`

### 每日配额

- 默认：10000 次/天
- 超过配额返回：`429 Too Many Requests`

响应头中会包含配额信息：
```
X-RateLimit-Limit: 1000
X-RateLimit-Remaining: 950
X-RateLimit-Reset: 1609459200
```

## API 示例

### 示例 1：调用您的业务 API

假设您的 Java 后端有一个 `/users` 接口：

**原始地址**：`http://your-backend:8080/users`

**通过开放平台访问**：`http://api.yourplatform.com/api/users`

```bash
curl -X GET \
  -H "X-API-Key: your_api_key" \
  http://api.yourplatform.com/api/users
```

### 示例 2：POST 请求

```bash
curl -X POST \
  -H "X-API-Key: your_api_key" \
  -H "Content-Type: application/json" \
  -d '{"name":"John","email":"john@example.com"}' \
  http://api.yourplatform.com/api/users
```

## 错误码

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权（API Key 无效或缺失）|
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 429 | 请求过多（超过限流或配额）|
| 500 | 服务器内部错误 |

## SDK 示例

### JavaScript/Node.js

```javascript
class OpenPlatformClient {
    constructor(apiKey) {
        this.apiKey = apiKey;
        this.baseURL = 'http://api.yourplatform.com';
    }
    
    async request(endpoint, options = {}) {
        const url = `${this.baseURL}${endpoint}`;
        const headers = {
            'X-API-Key': this.apiKey,
            'Content-Type': 'application/json',
            ...options.headers
        };
        
        const response = await fetch(url, {
            ...options,
            headers
        });
        
        if (!response.ok) {
            throw new Error(`API Error: ${response.status}`);
        }
        
        return response.json();
    }
    
    async get(endpoint) {
        return this.request(endpoint, { method: 'GET' });
    }
    
    async post(endpoint, data) {
        return this.request(endpoint, {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }
}

// 使用示例
const client = new OpenPlatformClient('your_api_key');

// GET 请求
const users = await client.get('/api/users');
console.log(users);

// POST 请求
const newUser = await client.post('/api/users', {
    name: 'John Doe',
    email: 'john@example.com'
});
console.log(newUser);
```

### Python

```python
import requests

class OpenPlatformClient:
    def __init__(self, api_key):
        self.api_key = api_key
        self.base_url = 'http://api.yourplatform.com'
    
    def request(self, method, endpoint, **kwargs):
        url = f"{self.base_url}{endpoint}"
        headers = {
            'X-API-Key': self.api_key,
            'Content-Type': 'application/json'
        }
        if 'headers' in kwargs:
            headers.update(kwargs['headers'])
        
        kwargs['headers'] = headers
        response = requests.request(method, url, **kwargs)
        response.raise_for_status()
        return response.json()
    
    def get(self, endpoint):
        return self.request('GET', endpoint)
    
    def post(self, endpoint, data):
        return self.request('POST', endpoint, json=data)

# 使用示例
client = OpenPlatformClient('your_api_key')

# GET 请求
users = client.get('/api/users')
print(users)

# POST 请求
new_user = client.post('/api/users', {
    'name': 'John Doe',
    'email': 'john@example.com'
})
print(new_user)
```

### Java

```java
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;

public class OpenPlatformClient {
    private final String apiKey;
    private final String baseURL;
    private final HttpClient httpClient;
    
    public OpenPlatformClient(String apiKey) {
        this.apiKey = apiKey;
        this.baseURL = "http://api.yourplatform.com";
        this.httpClient = HttpClient.newHttpClient();
    }
    
    public String get(String endpoint) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseURL + endpoint))
                .header("X-API-Key", apiKey)
                .header("Content-Type", "application/json")
                .GET()
                .build();
        
        HttpResponse<String> response = httpClient.send(
                request, 
                HttpResponse.BodyHandlers.ofString()
        );
        
        return response.body();
    }
    
    public String post(String endpoint, String jsonBody) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseURL + endpoint))
                .header("X-API-Key", apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        
        HttpResponse<String> response = httpClient.send(
                request, 
                HttpResponse.BodyHandlers.ofString()
        );
        
        return response.body();
    }
}

// 使用示例
OpenPlatformClient client = new OpenPlatformClient("your_api_key");

// GET 请求
String users = client.get("/api/users");
System.out.println(users);

// POST 请求
String jsonBody = "{\"name\":\"John Doe\",\"email\":\"john@example.com\"}";
String newUser = client.post("/api/users", jsonBody);
System.out.println(newUser);
```

## Webhook 回调（高级功能）

如果需要接收平台事件通知，可以配置 Webhook URL。

### 配置 Webhook

在开发者控制台中设置 Webhook URL，平台会在特定事件发生时向该 URL 发送 POST 请求。

### Webhook 事件

```json
{
    "event": "api.quota.warning",
    "timestamp": 1609459200,
    "data": {
        "apiKey": "your_api_key",
        "quotaUsed": 9000,
        "quotaLimit": 10000,
        "percentage": 90
    },
    "signature": "calculated_signature"
}
```

### 验证 Webhook 签名

```javascript
const crypto = require('crypto');

function verifyWebhookSignature(payload, signature, secret) {
    const calculatedSignature = crypto
        .createHmac('sha256', secret)
        .update(JSON.stringify(payload))
        .digest('hex');
    
    return signature === calculatedSignature;
}
```

## 最佳实践

### 1. 安全性

- ✅ 使用 HTTPS
- ✅ 不要在客户端代码中暴露 API Key
- ✅ 定期轮换 API Key
- ✅ 设置 IP 白名单
- ✅ 监控异常请求

### 2. 性能优化

- ✅ 使用连接池
- ✅ 实现客户端缓存
- ✅ 批量请求合并
- ✅ 合理设置超时时间

### 3. 错误处理

```javascript
async function callAPI() {
    try {
        const response = await client.get('/api/users');
        return response;
    } catch (error) {
        if (error.status === 429) {
            // 限流，等待重试
            await sleep(1000);
            return callAPI();
        } else if (error.status === 401) {
            // API Key 无效
            console.error('Invalid API Key');
        } else {
            // 其他错误
            console.error('API Error:', error);
        }
        throw error;
    }
}
```

### 4. 监控和日志

- 记录所有 API 调用
- 监控错误率和响应时间
- 设置配额告警
- 定期审查 API 使用情况

## 常见问题

### Q: 如何提高配额？

A: 请联系平台管理员，或在开发者控制台提交申请。

### Q: API Key 泄露怎么办？

A: 立即在开发者控制台吊销该 Key，并生成新的 Key。

### Q: 支持哪些 HTTP 方法？

A: 支持 GET、POST、PUT、DELETE、PATCH 等所有标准 HTTP 方法。

### Q: 如何测试 API？

A: 可以使用开发者控制台的在线测试工具，或使用 Postman 等工具。

## 联系支持

- 文档：https://docs.yourplatform.com
- 社区：https://community.yourplatform.com
- 邮箱：support@yourplatform.com
