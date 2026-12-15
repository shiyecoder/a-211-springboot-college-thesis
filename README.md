# 基于SpringBoot+Vue的高校毕业论文管理系统

**项目编号** `A-211`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-211，基于SpringBoot+Vue的高校毕业论文管理系统」。具体材料以回复为准。

## 项目简介

本系统为高校毕业论文（设计）全流程管理系统，基于B/S架构，采用SpringBoot + MyBatis后端技术栈与Vue3 + Element UI前端技术栈，实现选题申报、导师分配、文档提交与查重、评审答辩的全流程线上化管理。系统分为三大角色端：学生端、教师端、管理员端。

为管理员提供选题、文件、用户、菜单、角色、分组等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **管理员（admin）**　系统管理人员，负责用户管理、权限分配、基础数据维护、全流程监管与数据统计。
- **教师（teacher）**　指导教师，负责课题发布、选题审核、指导学生、评审答辩。
- **学生（student）**　毕业生，进行选题申报、论文提交、查重、答辩等操作。
- **角色列表**　查看所有角色，分页显示。
- 为角色分配菜单权限（菜单树形选择）。

#### 核心功能

**登录与注册**

- **用户登录**　支持用户名+密码登录，根据角色跳转到对应首页。
- **用户注册**　学生可自行注册账号，填写学号、姓名、学院、专业、班级等信息。
- **密码加密**　使用SHA-256加密存储密码。

**个人信息管理**

修改个人信息（姓名、手机号、邮箱等）。上传/更换头像（使用图片上传组件），上传后右上角同步显示。

**选题申报**

- **查看选题列表**　支持按课题名称、课题类型、导师姓名筛选，分页显示。
- **查看课题详情**　课题名称、类型、导师信息、课题要求、剩余名额等。
- **提交选题申报**　选择课题并提交申报申请。
- **查看申报状态**　待审核/已通过/未通过。
- **驳回重新申报**　申报未通过时可查看驳回理由并重新提交。

查看导师详细信息（研究方向、联系方式等）。

按阶段上传毕业论文文档（开题报告、中期报告、毕业论文、答辩PPT等）。

重复率超标时重新上传修改后文档。

**答辩管理**

查看答辩安排（分组、时间、地点、要求）。上传答辩材料（PPT、支撑材料等）。

**课题管理**

- **发布课题**　填写课题名称、类型、要求、名额限制等信息。
- 查看课题列表（分页），支持按名称、类型筛选。

- **审核选题申报**　通过/驳回，并填写审核意见。

**首页数据统计（Dashboard）**

- **选题统计图表**　各课题类型选题数量分布（饼图）。
- **学生论文进度统计**　各阶段学生数量分布（柱状图）。
- **查重结果统计**　通过/未通过/待查重比例（饼图）。
- **答辩成绩分布**　成绩区间分布（柱状图）。
- **月度论文提交趋势**　近12个月提交数量趋势（折线图）。
- 各学院选题情况统计（柱状图）。
- 导师指导学生数量TOP10（横向柱状图）。

**用户管理**

- **学生管理**　增删改查学生信息，支持按姓名、学号、学院、专业筛选，分页显示。
- **教师管理**　增删改查教师信息，支持按姓名、工号、学院筛选，分页显示。

**菜单管理**

- **菜单列表**　树形展示所有菜单。
- **注意**　在菜单管理和分配菜单界面中隐藏"菜单管理"选项。

**学院与专业管理**

- **学院管理**　增删改查学院信息。
- **专业管理**　增删改查专业信息，关联所属学院。

查看所有课题列表（分页），支持筛选。

查看所有选题申报记录（分页）。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/01.jpg)
[![演示视频 00:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/02.jpg)

[![演示视频 01:31](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/03.jpg)
[![演示视频 01:36](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/04.jpg)

[![演示视频 01:39](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/05.jpg)
[![演示视频 01:57](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/06.jpg)

[![演示视频 02:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/07.jpg)
[![演示视频 02:15](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-211/08.jpg)

图片来自演示视频截帧。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-211」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
