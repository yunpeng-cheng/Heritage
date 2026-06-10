
import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/front/home' },
    {
      path: '/manager',
      component: () => import('@/views/Manager.vue'),
      children: [
        { path: 'home', meta: { name: '系统首页' }, component: () => import('@/views/manager/Home.vue'), },
        { path: 'admin', meta: { name: '管理员信息' }, component: () => import('@/views/manager/Admin.vue'), },
        { path: 'user', meta: { name: '用户信息' }, component: () => import('@/views/manager/User.vue'), },
        { path: 'notice', meta: { name: '系统公告' }, component: () => import('@/views/manager/Notice.vue'), },
        { path: 'carousel', meta: { name: '轮播图管理' }, component: () => import('@/views/manager/Carousel.vue'), },
        { path: 'category', meta: { name: '分类管理' }, component: () => import('@/views/manager/Category.vue'), },
        { path: 'heritage', meta: { name: '非遗信息管理' }, component: () => import('@/views/manager/Heritage.vue'), },
        { path: 'activity', meta: { name: '非遗活动管理' }, component: () => import('@/views/manager/Activity.vue'), },
        { path: 'enroll', meta: { name: '活动审核管理' }, component: () => import('@/views/manager/Enroll.vue'), },
        { path: 'video', meta: { name: '非遗视频管理' }, component: () => import('@/views/manager/Video.vue'), },
        { path: 'goods', meta: { name: '非遗商品管理' }, component: () => import('@/views/manager/Goods.vue'), },
        { path: 'order', meta: { name: '商品订单管理' }, component: () => import('@/views/manager/HeritageOrder.vue'), },
        { path: 'logistics', meta: { name: '物流管理' }, component: () => import('@/views/manager/LogisticsManage.vue'), },
        { path: 'feedback', meta: { name: '意见反馈管理' }, component: () => import('@/views/manager/Feedback.vue'), },
        { path: 'comment', meta: { name: '评论管理' }, component: () => import('@/views/manager/Comment.vue'), },
        { path: 'person', meta: { name: '个人资料' }, component: () => import('@/views/manager/Person.vue'), },
        { path: 'password', meta: { name: '修改密码' }, component: () => import('@/views/manager/Password.vue'), },
        { path: 'data', meta: { name: '数据统计' }, component: () => import('@/views/manager/Data.vue'), },
        { path: 'contentGenerate', meta: { name: '内容生成' }, component: () => import('@/views/manager/ContentGenerate.vue'), },

      ]
    },
    {
      path: '/front',
      component: () => import('@/views/Front.vue'),
      children: [
        { path: 'home', component: () => import('@/views/front/Home.vue'), },
        { path: 'person', component: () => import('@/views/front/Person.vue'), },
        { path: 'password', component: () => import('@/views/front/Password.vue'), },
        { path: 'heritagedetail', component: () => import('@/views/front/HeritageDetail.vue'), },
        { path: 'heritage', component: () => import('@/views/front/Heritage.vue'), },
        { path: 'video', component: () => import('@/views/front/Video.vue'), },
        { path: 'videodetail', component: () => import('@/views/front/VideoDetail.vue'), },
        { path: 'activity', component: () => import('@/views/front/Activity.vue'), },
        { path: 'activitydetail', component: () => import('@/views/front/ActivityDetail.vue'), },
        { path: 'userenroll', component: () => import('@/views/front/UserEnroll.vue'), },
        { path: 'notice', component: () => import('@/views/front/Notice.vue'), },
        { path: 'userfeedback', component: () => import('@/views/front/UserFeedback.vue'), },
        { path: 'usercollect', component: () => import('@/views/front/UserCollect.vue'), },
        { path: 'goods', component: () => import('@/views/front/Goods.vue'), },
        { path: 'goodsdetail', component: () => import('@/views/front/GoodsDetail.vue'), },
        { path: 'orderconfirm', component: () => import('@/views/front/OrderConfirm.vue'), },
        { path: 'pay', component: () => import('@/views/front/Pay.vue'), },
        { path: 'paysuccess', component: () => import('@/views/front/PaySuccess.vue'), },
        { path: 'address', component: () => import('@/views/front/Address.vue'), },
        { path: 'orderlist', component: () => import('@/views/front/OrderList.vue'), },
        { path: 'orderdetail', component: () => import('@/views/front/OrderDetail.vue'), },
        { path: 'aiqa', component: () => import('@/views/front/AIQA.vue'), },

      ]
    },
    { path: '/login', component: () => import('@/views/Login.vue') },
    { path: '/adminLogin', component: () => import('@/views/AdminLogin.vue') },
    { path: '/register', component: () => import('@/views/Register.vue') },
    { path: '/forgotPassword', component: () => import('@/views/ForgotPassword.vue') },
    { path: '/404', component: () => import('@/views/404.vue') },
    { path: '/:pathMatch(.*)', redirect: '/404' }
  ]
})

//解决页面不在最上部的问题
router.beforeEach((to, from, next) => {
  window.scrollTo(0, 0);
  next();
});

export default router
