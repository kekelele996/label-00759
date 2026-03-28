# 多阶段构建 - 编译阶段
FROM --platform=$BUILDPLATFORM node:18-alpine AS builder

WORKDIR /app

# 复制package.json先安装依赖，利用Docker缓存
COPY package.json ./
RUN npm install --registry=https://registry.npmmirror.com

# 复制源码并构建
COPY . .
RUN npm run build

# 运行阶段 - 使用nginx托管
FROM nginx:alpine

# 复制构建产物到nginx目录
COPY --from=builder /app/dist /usr/share/nginx/html

# 复制nginx配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
