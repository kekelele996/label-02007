import request from './request'

export const getRecords = (params) => request.get('/records', { params })

export const createRecord = (data) => request.post('/records', data)

export const updateRecord = (id, data) => request.put(`/records/${id}`, data)

export const deleteRecord = (id) => request.delete(`/records/${id}`)
