import request from './request'

export const getSummary = (params) => request.get('/statistics/summary', { params })

export const getCategoryStats = (params) => request.get('/statistics/category', { params })

export const getTrendStats = (params) => request.get('/statistics/trend', { params })
