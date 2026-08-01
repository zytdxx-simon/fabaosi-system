import {resolve} from 'path'
import type {ConfigEnv, UserConfig} from 'vite'
import {loadEnv} from 'vite'
import {createVitePlugins} from './build/vite'
import {exclude, include} from "./build/vite/optimize"
import type { Plugin } from 'vite'
// 当前执行node命令时文件夹的地址(工作目录)
const root = process.cwd()

// 路径查找
function pathResolve(dir: string) {
    return resolve(root, '.', dir)
}

// https://vitejs.dev/config/
export default ({command, mode}: ConfigEnv): UserConfig => {
    let env = {} as any
    const isBuild = command === 'build'
    if (!isBuild) {
        env = loadEnv((process.argv[3] === '--mode' ? process.argv[4] : process.argv[3]), root)
    } else {
        env = loadEnv(mode, root)
    }
    return {
        base: env.VITE_BASE_PATH,
        root: root,
        // 服务端渲染
        server: {
            //#port: env.VITE_PORT, // 端口号
			port: 3000, // 端口
            host: "0.0.0.0",
            open: env.VITE_OPEN === 'true',
            // 本地跨域代理. 目前注释的原因：暂时没有用途，server 端已经支持跨域
            // proxy: {
            //   ['/admin-api']: {
            //     target: env.VITE_BASE_URL,
            //     ws: false,
            //     changeOrigin: true,
            //     rewrite: (path) => path.replace(new RegExp(`^/admin-api`), ''),
            //   },
            // },
        },
        // 项目使用的vite插件。 单独提取到build/vite/plugin中管理
        plugins: createVitePlugins(),
        css: {
            preprocessorOptions: {
                scss: {
                    additionalData: '@use "@/styles/variables.scss" as *;',
                    javascriptEnabled: true,
                    silenceDeprecations: ["legacy-js-api"], // 参考自 https://stackoverflow.com/questions/78997907/the-legacy-js-api-is-deprecated-and-will-be-removed-in-dart-sass-2-0-0
                }
            }
        },
        resolve: {
            extensions: ['.mjs', '.js', '.ts', '.jsx', '.tsx', '.json', '.scss', '.css'],
            alias: [
                {
                    find: 'vue-i18n',
                    replacement: 'vue-i18n/dist/vue-i18n.cjs.js'
                },
                {
                    find: /\@\//,
                    replacement: `${pathResolve('src')}/`
                }
            ]
        },
        build: {
            minify: 'esbuild', // 使用 esbuild 替代 terser，构建速度提升 10-20 倍
            outDir: env.VITE_OUT_DIR || 'dist',
            sourcemap: false,
            // brotliSize: false,
            chunkSizeWarningLimit: 2000, // 提高 chunk 大小警告限制
            rollupOptions: {
                output: {
                    // 添加时间戳到文件名，解决浏览器缓存问题
                    entryFileNames: `assets/[name]-[hash]-${Date.now()}.js`,
                    chunkFileNames: `assets/[name]-[hash]-${Date.now()}.js`,
                    assetFileNames: `assets/[name]-[hash]-${Date.now()}[extname]`,
                    manualChunks: {
                      echarts: ['echarts'], // 将 echarts 单独打包
                      'form-create': ['@form-create/element-ui'],
                      'form-designer': ['@form-create/designer'],
                      'vant': ['vant'], // 将 vant 单独打包
                      'vue-vendor': ['vue', 'vue-router', 'pinia'], // 将 Vue 相关库打包
                    }
                }
            },
        },
        optimizeDeps: {include, exclude}
    }
}
