-- 初始化基础数据
-- V2: 插入系统初始化数据

-- 插入默认部门
INSERT INTO `sys_dept` (`id`, `parent_id`, `name`, `code`, `order_num`, `leader`, `phone`, `email`, `status`, `remark`, `create_by`, `update_by`) VALUES
(100, 0, '总部', 'HQ', 1, '系统管理员', '13800138000', 'admin@speromind.com', 1, '公司总部', 1, 1),
(101, 100, '技术部', 'TECH', 1, '技术总监', '13800138001', 'tech@speromind.com', 1, '技术研发部门', 1, 1),
(102, 100, '市场部', 'MARKET', 2, '市场总监', '13800138002', 'market@speromind.com', 1, '市场营销部门', 1, 1),
(103, 100, '人事部', 'HR', 3, '人事总监', '13800138003', 'hr@speromind.com', 1, '人力资源部门', 1, 1);

-- 插入默认岗位
INSERT INTO `sys_position` (`id`, `name`, `code`, `order_num`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, '总经理', 'CEO', 1, 1, '公司总经理', 1, 1),
(2, '技术总监', 'CTO', 2, 1, '技术部门负责人', 1, 1),
(3, '市场总监', 'CMO', 3, 1, '市场部门负责人', 1, 1),
(4, '人事总监', 'HRD', 4, 1, '人事部门负责人', 1, 1),
(5, '高级工程师', 'SE', 5, 1, '高级软件工程师', 1, 1),
(6, '普通员工', 'STAFF', 6, 1, '普通员工', 1, 1);

-- 插入默认角色
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `description`, `order_num`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, 'admin', '超级管理员', '系统超级管理员，拥有所有权限', 1, 1, '系统内置角色', 1, 1),
(2, 'manager', '管理员', '系统管理员，拥有大部分管理权限', 2, 1, '系统内置角色', 1, 1),
(3, 'user', '普通用户', '普通用户，拥有基本查询权限', 3, 1, '系统内置角色', 1, 1);

-- 插入系统菜单
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `path`, `component`, `redirect`, `menu_type`, `permission_code`, `icon`, `title`, `order_no`, `hide_menu`, `ignore_keep_alive`, `affix`, `status`, `remark`, `create_by`, `update_by`) VALUES
-- 一级菜单
(1, 0, 'Dashboard', '/dashboard', '/dashboard/index', NULL, 1, NULL, 'ion:grid-outline', '仪表盘', 1, 0, 0, 0, 1, '仪表盘菜单', 1, 1),
(2, 0, 'System', '/system', 'LAYOUT', '/system/user', 0, NULL, 'ion:settings-outline', '系统管理', 10, 0, 0, 0, 1, '系统管理菜单', 1, 1),

-- 系统管理子菜单
(100, 2, 'User', '/system/user', '/system/user/index', NULL, 1, 'system:user:view', 'ant-design:user-outlined', '用户管理', 1, 0, 0, 0, 1, '用户管理菜单', 1, 1),
(101, 2, 'Role', '/system/role', '/system/role/index', NULL, 1, 'system:role:view', 'ant-design:team-outlined', '角色管理', 2, 0, 0, 0, 1, '角色管理菜单', 1, 1),
(102, 2, 'Menu', '/system/menu', '/system/menu/index', NULL, 1, 'system:menu:view', 'ant-design:menu-outlined', '菜单管理', 3, 0, 0, 0, 1, '菜单管理菜单', 1, 1),
(103, 2, 'Dept', '/system/dept', '/system/dept/index', NULL, 1, 'system:dept:view', 'ant-design:apartment-outlined', '部门管理', 4, 0, 0, 0, 1, '部门管理菜单', 1, 1),

-- 用户管理按钮权限
(1000, 100, 'UserQuery', NULL, NULL, NULL, 2, 'system:user:query', NULL, '用户查询', 1, 1, 1, 0, 1, '用户查询按钮', 1, 1),
(1001, 100, 'UserAdd', NULL, NULL, NULL, 2, 'system:user:add', NULL, '用户新增', 2, 1, 1, 0, 1, '用户新增按钮', 1, 1),
(1002, 100, 'UserEdit', NULL, NULL, NULL, 2, 'system:user:edit', NULL, '用户编辑', 3, 1, 1, 0, 1, '用户编辑按钮', 1, 1),
(1003, 100, 'UserDelete', NULL, NULL, NULL, 2, 'system:user:delete', NULL, '用户删除', 4, 1, 1, 0, 1, '用户删除按钮', 1, 1),
(1004, 100, 'UserResetPassword', NULL, NULL, NULL, 2, 'system:user:reset-password', NULL, '重置密码', 5, 1, 1, 0, 1, '重置密码按钮', 1, 1),

-- 角色管理按钮权限
(1010, 101, 'RoleQuery', NULL, NULL, NULL, 2, 'system:role:query', NULL, '角色查询', 1, 1, 1, 0, 1, '角色查询按钮', 1, 1),
(1011, 101, 'RoleAdd', NULL, NULL, NULL, 2, 'system:role:add', NULL, '角色新增', 2, 1, 1, 0, 1, '角色新增按钮', 1, 1),
(1012, 101, 'RoleEdit', NULL, NULL, NULL, 2, 'system:role:edit', NULL, '角色编辑', 3, 1, 1, 0, 1, '角色编辑按钮', 1, 1),
(1013, 101, 'RoleDelete', NULL, NULL, NULL, 2, 'system:role:delete', NULL, '角色删除', 4, 1, 1, 0, 1, '角色删除按钮', 1, 1),
(1014, 101, 'RoleAssignMenu', NULL, NULL, NULL, 2, 'system:role:assign-menu', NULL, '分配菜单', 5, 1, 1, 0, 1, '分配菜单按钮', 1, 1),

-- 菜单管理按钮权限
(1020, 102, 'MenuQuery', NULL, NULL, NULL, 2, 'system:menu:query', NULL, '菜单查询', 1, 1, 1, 0, 1, '菜单查询按钮', 1, 1),
(1021, 102, 'MenuAdd', NULL, NULL, NULL, 2, 'system:menu:add', NULL, '菜单新增', 2, 1, 1, 0, 1, '菜单新增按钮', 1, 1),
(1022, 102, 'MenuEdit', NULL, NULL, NULL, 2, 'system:menu:edit', NULL, '菜单编辑', 3, 1, 1, 0, 1, '菜单编辑按钮', 1, 1),
(1023, 102, 'MenuDelete', NULL, NULL, NULL, 2, 'system:menu:delete', NULL, '菜单删除', 4, 1, 1, 0, 1, '菜单删除按钮', 1, 1);

-- 插入默认管理员用户 (密码: admin123)
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `avatar`, `email`, `phone`, `sex`, `dept_id`, `position_id`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, 'admin', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWy', '超级管理员', NULL, 'admin@speromind.com', '13800138000', 1, 100, 1, 1, '系统默认管理员', 1, 1);

-- 插入用户角色关联
INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`, `create_by`, `update_by`) VALUES
(1, 1, 1, 1, 1);

-- 为超级管理员角色分配所有菜单权限
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `create_by`, `update_by`) VALUES
-- 一级和二级菜单
(1, 1, 1, 1, 1),
(2, 1, 2, 1, 1),
(3, 1, 100, 1, 1),
(4, 1, 101, 1, 1),
(5, 1, 102, 1, 1),
(6, 1, 103, 1, 1),
-- 按钮权限
(100, 1, 1000, 1, 1),
(101, 1, 1001, 1, 1),
(102, 1, 1002, 1, 1),
(103, 1, 1003, 1, 1),
(104, 1, 1004, 1, 1),
(110, 1, 1010, 1, 1),
(111, 1, 1011, 1, 1),
(112, 1, 1012, 1, 1),
(113, 1, 1013, 1, 1),
(114, 1, 1014, 1, 1),
(120, 1, 1020, 1, 1),
(121, 1, 1021, 1, 1),
(122, 1, 1022, 1, 1),
(123, 1, 1023, 1, 1);

-- 为管理员角色分配部分菜单权限（排除用户管理）
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `create_by`, `update_by`) VALUES
(200, 2, 1, 1, 1),
(201, 2, 2, 1, 1),
(202, 2, 101, 1, 1),
(203, 2, 102, 1, 1),
(204, 2, 103, 1, 1),
-- 角色管理按钮权限
(210, 2, 1010, 1, 1),
(211, 2, 1011, 1, 1),
(212, 2, 1012, 1, 1),
(213, 2, 1013, 1, 1),
(214, 2, 1014, 1, 1),
-- 菜单管理按钮权限
(220, 2, 1020, 1, 1),
(221, 2, 1021, 1, 1),
(222, 2, 1022, 1, 1),
(223, 2, 1023, 1, 1);

-- 为普通用户角色分配基本查询权限
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `create_by`, `update_by`) VALUES
(300, 3, 1, 1, 1),
(301, 3, 100, 1, 1),
(302, 3, 101, 1, 1),
(303, 3, 102, 1, 1),
(304, 3, 103, 1, 1),
-- 查询权限
(310, 3, 1000, 1, 1),
(311, 3, 1010, 1, 1),
(312, 3, 1020, 1, 1);
