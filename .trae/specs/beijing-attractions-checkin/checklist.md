# 北京城六区景点打卡系统 - 检查清单

## 后端实现检查

- [ ] 1. Spring Boot 项目创建成功，依赖配置正确
- [ ] 2. MySQL 数据库表创建正确（attractions、checkins）
- [ ] 3. 后端实体类正确实现
- [ ] 4. AttractionController API 接口正常工作
  - [ ] GET /api/attractions 返回所有景点
  - [ ] GET /api/attractions/by-district/{district} 按区域查询
- [ ] 5. CheckinController API 接口正常工作
  - [ ] GET /api/checkins 返回打卡记录
  - [ ] POST /api/checkins 打卡功能正常
  - [ ] DELETE /api/checkins/{attractionId} 取消打卡正常
- [ ] 6. StatisticsController API 接口正常工作
  - [ ] GET /api/checkins/statistics 返回各区统计数据

## 前端实现检查

- [ ] 7. Vue 3 项目创建成功
- [ ] 8. 地图组件正确加载并显示北京城六区
- [ ] 9. 景点标记正确显示在地图上
- [ ] 10. 点击标记显示景点信息弹窗
- [ ] 11. 打卡按钮功能正常
- [ ] 12. 取消打卡功能正常
- [ ] 13. 已打卡景点显示发光效果
- [ ] 14. 侧边栏区域列表正确显示
- [ ] 15. 各区域进度百分比正确计算
- [ ] 16. 进度条正确展示

## 数据检查

- [ ] 17. 城六区景点初始数据已导入
- [ ] 18. 景点数据包含：名称、分类、区域、经纬度、地址

## 整体检查

- [ ] 19. 前后端联调正常
- [ ] 20. 页面刷新后打卡状态保持
- [ ] 21. 视觉设计与规格一致
