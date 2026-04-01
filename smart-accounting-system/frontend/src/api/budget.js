import request from './request'

export const getBudgets = (budgetMonth) => request.get('/budgets', { params: { budgetMonth } })

export const getBudgetById = (id) => request.get(`/budgets/${id}`)

export const getBudgetProgress = (budgetMonth) => request.get('/budgets/progress', { params: { budgetMonth } })

export const createBudget = (data) => request.post('/budgets', data)

export const updateBudget = (id, data) => request.put(`/budgets/${id}`, data)

export const deleteBudget = (id) => request.delete(`/budgets/${id}`)

export const checkBudgetWarning = (recordMonth, newExpense) => request.post('/budgets/check-warning', null, { params: { recordMonth, newExpense } })
