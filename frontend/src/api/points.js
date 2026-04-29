import request from '@/utils/request'

export function getPointsInfo() {
  return request({
    url: '/points/info',
    method: 'get'
  })
}

export function getPointRecords(params) {
  return request({
    url: '/points/records',
    method: 'get',
    params
  })
}

export function exchangeCoupon(couponId) {
  return request({
    url: `/points/exchange/${couponId}`,
    method: 'post'
  })
}

export function getCoupons(params) {
  return request({
    url: '/points/coupons',
    method: 'get',
    params
  })
}

export function getUserCoupons(params) {
  return request({
    url: '/points/user-coupons',
    method: 'get',
    params
  })
}

export function createCoupon(data) {
  return request({
    url: '/points/coupons',
    method: 'post',
    data
  })
}

export function updateCoupon(data) {
  return request({
    url: '/points/coupons',
    method: 'put',
    data
  })
}

export function deleteCoupon(id) {
  return request({
    url: `/points/coupons/${id}`,
    method: 'delete'
  })
}

export function useCoupon(userCouponId, orderNo) {
  return request({
    url: `/points/use-coupon/${userCouponId}`,
    method: 'post',
    params: { orderNo }
  })
}