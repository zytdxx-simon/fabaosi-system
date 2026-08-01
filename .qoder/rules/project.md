---
trigger: always_on
---
我的后端代码都在qinlan-module-fabaosi 这个目录下，请不要修改到其他地方了。
我的前端代码都在yudao-ui-admin-vue3下面，主要在views的fabaosi下面

技术栈，前端vue3，后端java8 。

生成代码的时候，记住，获取列表的时候，最大的pageSize是200！
系统中的状态，和其他字段，不要使用魔法数字，1,2,3等表示，需要用枚举值，并使用字符串来表示有业务含义的，这样存到数据库里面，也是字符串，利于维护！