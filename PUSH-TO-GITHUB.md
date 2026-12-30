# 推送到 GitHub（网络受限时的替代方案）

GitHub 仓库已在浏览器里创建好：<https://github.com/naiwa-dan/ruoyicjh>

但当前网络环境无法直连 `https://github.com/...git`（502 / 连接超时），本机也没有可用的 GitHub 个人访问令牌，所以命令行 `git push` 推不上去。任选下面一种方式完成推送。

---

## 方案一：换用有代理的终端（最简单）

给当前终端设置可用代理后执行：

```bash
# PowerShell（把 7897 换成你的代理端口）
$env:HTTPS_PROXY = "http://127.0.0.1:7897"
$env:HTTP_PROXY  = "http://127.0.0.1:7897"

cd D:/workspace4java/ruoyi-cloud-ai
git remote add github https://github.com/naiwa-dan/ruoyicjh.git
git push -u github master
```

提示输入 GitHub 用户名/密码时，密码要填 **Personal Access Token**（GitHub → Settings → Developer settings → Personal access tokens → 勾选 `repo` 权限）。

若本机开的是 Clash / v2ray 等，也可直接在 Git 里单独设置代理：

```bash
git config --global http.https://github.com.proxy http://127.0.0.1:7897
git push -u github master
git config --global --unset http.https://github.com.proxy   # 推完可去掉
```

## 方案二：用浏览器上传（无需代理、无需令牌）

1. 在仓库页面点击「添加文件 → 上传文件」，或访问  
   <https://github.com/naiwa-dan/ruoyicjh/upload>
2. 把 `D:/workspace4java/ruoyi-cloud-ai` 整个目录拖进去
   - 注意：GitHub 网页上传对单文件体积要求 **< 25MB**，且文件夹层级需要保持；本仓库文件都很小，无大文件。
3. 底部填提交信息 → Commit changes。

> 方式二只能得到一次普通提交，历史记录不会保留 commit 信息。

## 方案三：用 GitHub 的「导入仓库」

GitHub → New → Import a repository，填 Gitee 地址：

```
https://gitee.com/rixuancjh/ruoyicjh.git
```

GitHub 服务器会自己去拉取，不需要你本地有代理，耗时约 1～2 分钟。这是最省事的公开仓库同步方式。

## 方案四：给我一个 GitHub Token

在 GitHub 生成带 `repo` 权限的经典 Token 后告诉我（**不要在聊天里直接贴明文**，可放在本机文件里让我读），我可以用它通过 API 把内容写进仓库。

---

当前状态：
- 本地仓库 `master` = `faa8595`，工作区干净
- `origin` → Gitee（已推送）
- `github` → https://github.com/naiwa-dan/ruoyicjh.git（待推送）
