const { createProxyMiddleware } = require("http-proxy-middleware");

const target = process.env.REACT_APP_DEV_API_TARGET || "http://127.0.0.1:9000";

module.exports = function setupProxy(app) {
  app.use(
    "/api/ws",
    createProxyMiddleware({
      target,
      changeOrigin: true,
      ws: true,
      pathRewrite: {
        "^/api": "",
      },
      logLevel: "silent",
    })
  );

  app.use(
    "/api",
    createProxyMiddleware({
      target,
      changeOrigin: true,
      ws: false,
      pathRewrite: {
        "^/api": "",
      },
      logLevel: "silent",
    })
  );
};
