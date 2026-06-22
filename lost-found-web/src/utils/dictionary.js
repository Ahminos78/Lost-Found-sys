/**
 * 前端常量字典
 * 集中管理物品类型、状态等枚举的中文标签和Element Plus颜色映射
 */

// 物品类型
export const ARTICLE_TYPE = {
  LOST: '寻物启事',
  FOUND: '拾物招领'
}

export const ARTICLE_TYPE_TAG = {
  LOST: 'danger',
  FOUND: 'success'
}

// 物品状态
export const ARTICLE_STATE = {
  PENDING: '待认领',
  CLAIMED: '已认领',
  EXPIRED: '已过期'
}

export const ARTICLE_STATE_TAG = {
  PENDING: 'warning',
  CLAIMED: 'success',
  EXPIRED: 'info'
}

// 认领申请状态
export const APPLICATION_STATE = {
  PENDING: '审核中',
  APPROVED: '已批准',
  REJECTED: '已驳回'
}

export const APPLICATION_STATE_TAG = {
  PENDING: 'warning',
  APPROVED: 'success',
  REJECTED: 'danger'
}

// 角色
export const ROLE_LABEL = {
  USER: '普通用户',
  ADMIN: '管理员'
}
