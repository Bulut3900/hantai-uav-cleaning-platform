# 第一阶段：编译 Vue 代码
FROM node:20-alpine AS build-stage
WORKDIR /app

# 【修改这里】：加上 cleaning-frontend/ 前缀
COPY cleaning-frontend/package*.json ./

RUN npm install --registry=https://registry.npmmirror.com

# 【修改这里】：把前端源码拷进去
COPY cleaning-frontend/ .

RUN npm run build

# 第二阶段：用 Nginx 托管打包后的静态文件
FROM nginx:alpine AS production-stage
COPY --from=build-stage /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]