# 直接使用 Nginx 基础镜像
FROM nginx:alpine

# 只需要把本地已经打包好的 dist 目录拷进去
# 注意：因为你本地 frontend 目录下可能还嵌套了一层，所以如果是直接放在 frontend 下，就是 COPY dist
# 如果你本地 dist 在 cleaning-frontend/dist，那就写 COPY cleaning-frontend/dist
COPY cleaning-frontend/dist /usr/share/nginx/html

# 拷贝 Nginx 配置文件
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]