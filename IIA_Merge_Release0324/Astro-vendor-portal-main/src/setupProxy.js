// const { createProxyMiddleware } = require('http-proxy-middleware');

// module.exports = function (app) {
//   // app.use(
//   //   "/api",
//   //   createProxyMiddleware({
//   //     target: "http://localhost:8081",
//   //     changeOrigin: true,
//   //     pathRewrite: { "^/api": "/astro-service/api" },
//   //   })
//   // );
//   app.use(
//   "/api",
//   createProxyMiddleware({
//     target: "http://localhost:8081",
//     changeOrigin: true,

//     pathRewrite: (path, req) => {
//       console.log("BEFORE REWRITE:", path);

//       const newPath = path.replace(
//         /^\/api/,
//         "/astro-service/api"
//       );

//       console.log("AFTER REWRITE:", newPath);

//       return newPath;
//     },

//     on: {
//       proxyReq: (proxyReq, req) => {
//         console.log("FINAL BACKEND URL:", proxyReq.path);
//       }
//     }
//   })
// );
//   app.use(
//     "/file",
//     createProxyMiddleware({
//       target: "http://localhost:8081",
//       changeOrigin: true,
//       pathRewrite: { "^/file": "/astro-service/file" },
//     })
//   );
// };


const { createProxyMiddleware } = require('http-proxy-middleware');

console.log("========== SETUP PROXY FILE LOADED ==========");

module.exports = function (app) {

  console.log("========== REGISTERING API PROXY ==========");

  app.use(
    "/api",
    createProxyMiddleware({
      target: "http://localhost:8081",
      changeOrigin: true,

      pathRewrite: (path, req) => {
        console.log("BEFORE REWRITE:", path);

        const newPath = path.replace(
          /^\/api/,
          "/astro-service/api"
        );

        console.log("AFTER REWRITE:", newPath);

        return newPath;
      },

      on: {
        proxyReq: (proxyReq, req) => {
          console.log("FINAL BACKEND URL:", proxyReq.path);
        }
      }
    })
  );

  app.use(
    "/file",
    createProxyMiddleware({
      target: "http://localhost:8081",
      changeOrigin: true,
      pathRewrite: {
        "^/file": "/astro-service/file"
      }
    })
  );
};