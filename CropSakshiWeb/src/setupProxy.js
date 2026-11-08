// Dev proxy: /api/* -> CropSakshi backend (strip /api).
const { createProxyMiddleware } = require("http-proxy-middleware");
const target = process.env.REACT_APP_DEV_API_TARGET || "http://127.0.0.1:9100";
module.exports = function setupProxy(app) {
  app.use("/api", createProxyMiddleware({ target, changeOrigin: true, pathRewrite: { "^/api": "" }, logLevel: "silent" }));
};
