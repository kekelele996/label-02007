import request from './request'

export const getBudgetsByMonth = (budgetMonth) => request.get('/budgets', { params: { budgetMonth } })

export const getBudgetById = (id) => request.get(`/budgets/${id}`)

export const getBudgetStatus = (budgetMonth) => request.get('/budgets/status', { params: { budgetMonth } })

export const checkBudgetBeforeCreate = (categoryId, amount, recordDate) => 
  request.get('/budgets/check', { params: { categoryId, amount, recordDate } })

export const createBudget = (data) => request.post('/budgets', data)

export const updateBudget = (id, data) => request.put(`/budgets/${id}`, data)

export const deleteBudget = (id) => request.delete(`/budgets/${id}`)
