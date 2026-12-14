# k3s-quickstart

一套最小可运行的 Spring Cloud + Vue 微服务，用于在 3 节点 k3s 集群上跟做练习。

```text
浏览器 ──▶ Traefik Ingress :80
             ├── /     ──▶ web-frontend (Nginx :80)
             └── /api  ──▶ gateway-service :8080
                             ├── /api/auth/**     ──▶ auth-service:8081
                             └── /api/products/** ──▶ product-service:8082 ──▶ MySQL（集群外）
```

## 目录

```text
backend/        三个 Spring Boot 服务（auth / product / gateway）及 Dockerfile
frontend/       Vue 3 前端、nginx.conf 及 Dockerfile
k8s/            按编号排序的 K8s 清单，可直接 kubectl apply -f k8s/
k8s/templates/  Secret 示例、Portainer 清单（不会被 apply -f k8s/ 误应用）
sql/init.sql    建库建表 + 测试账号 + 5 条商品数据
```

## 公开镜像

已构建 `linux/amd64` + `linux/arm64` 多架构镜像，无需登录即可拉取：

```text
crpi-5c9xmyxxhlf6un3l.cn-hangzhou.personal.cr.aliyuncs.com/lcdzzz-docker/k3s-shop-auth:v1
crpi-5c9xmyxxhlf6un3l.cn-hangzhou.personal.cr.aliyuncs.com/lcdzzz-docker/k3s-shop-product:v1
crpi-5c9xmyxxhlf6un3l.cn-hangzhou.personal.cr.aliyuncs.com/lcdzzz-docker/k3s-shop-gateway:v1
crpi-5c9xmyxxhlf6un3l.cn-hangzhou.personal.cr.aliyuncs.com/lcdzzz-docker/k3s-shop-frontend:v1
```

只想练 k3s 可以直接用这些镜像；想练容器化，可以自己构建（见文末）。

## 快速开始

### 1. 准备 MySQL 8.x

任意一台 k3s Worker 节点能访问到的 MySQL 即可，导入初始化脚本：

```bash
mysql -h <MySQL地址> -u root -p < sql/init.sql
```

测试账号：`admin / admin123`。

### 2. 修改数据库地址

编辑 `k8s/01-configmap.yaml`，把 `DB_HOST` 改成你的 MySQL 地址（用户名不是 root 的话一并修改 `DB_USERNAME`）。

### 3. 给 Worker 打标签

业务 Pod 通过 `nodeSelector: node-role=app` 调度到 Worker：

```bash
kubectl label node <worker1> <worker2> node-role=app
```

### 4. 部署

```bash
kubectl apply -f k8s/00-namespace.yaml

kubectl create secret generic k3s-shop-secret -n k3s-shop \
  --from-literal=DB_PASSWORD='<MySQL密码>' \
  --from-literal=JWT_SECRET='<至少32位随机字符串>'

kubectl apply -f k8s/
kubectl get pods -n k3s-shop -o wide -w
```

### 5. 验收

浏览器打开 `http://<任一节点IP>`，用 `admin / admin123` 登录，能看到 5 条商品即成功。

## 可选：Portainer

```bash
kubectl apply -f k8s/templates/portainer-custom.yaml
```

访问 `https://<节点IP>:30779`，5 分钟内完成管理员初始化。

## 自己构建镜像

```bash
export REGISTRY="<你的仓库前缀>"
export TAG="v1"

cd backend
for svc in auth product gateway; do
  docker buildx build --platform linux/amd64,linux/arm64 --provenance=false --sbom=false \
    -f ${svc}-service/Dockerfile -t "$REGISTRY/k3s-shop-${svc}:$TAG" --push .
done

cd ../frontend
docker buildx build --platform linux/amd64,linux/arm64 --provenance=false --sbom=false \
  -t "$REGISTRY/k3s-shop-frontend:$TAG" --push .
```

多架构构建需要 `docker-container` 驱动的 builder（`docker buildx create --use --driver docker-container`）。`--provenance=false --sbom=false` 是为了兼容阿里云 ACR 个人版，推 Docker Hub 可以去掉。

然后把 `k8s/03~06-*.yaml` 中的 `image` 换成你的地址。私有仓库还需创建 `docker-registry` 类型的 Secret 并在 Deployment 中配置 `imagePullSecrets`。

## 排障速查

| 现象 | 先执行 | 常见原因 |
|---|---|---|
| ImagePullBackOff | `kubectl describe pod` | 镜像地址写错；私有仓库未配置拉取凭证 |
| CrashLoopBackOff | `kubectl logs --previous` | Secret 缺 DB_PASSWORD/JWT_SECRET；JWT 不足 32 位；连不上 MySQL |
| OOMKilled（137） | `kubectl describe pod` | limits 偏小或 `-Xmx` 偏大 |
| Pending | `kubectl describe pod` | Worker 未打 `node-role=app` 标签；节点内存不足 |
| /api 返回 404 | `kubectl describe ing -n k3s-shop` | Ingress 未匹配；gateway 未 Ready |
