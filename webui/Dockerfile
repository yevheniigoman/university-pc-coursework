FROM node:24-alpine AS builder
WORKDIR /builder

RUN corepack enable

COPY package.json pnpm-lock.yaml ./
RUN pnpm install --frozen-lockfile

COPY . .
RUN pnpm build

FROM node:24-alpine
WORKDIR /app

RUN npm install -g serve

COPY --from=builder /builder/dist ./dist

EXPOSE 3000

ENTRYPOINT ["serve", "dist", "-l", "3000"]