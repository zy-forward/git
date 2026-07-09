import { get, post, put, del } from './request'

export function createSurvey(data) {
  return post('/survey', data)
}

export function updateSurvey(id, data) {
  return put(`/survey/${id}`, data)
}

export function deleteSurvey(id) {
  return del(`/survey/${id}`)
}

export function getSurvey(id) {
  return get(`/survey/${id}`)
}

export function getMySurveys(page = 1, size = 10) {
  return get('/survey/my', { page, size })
}

export function getAllSurveys(page = 1, size = 10) {
  return get('/survey/all', { page, size })
}

export function publishSurvey(id) {
  return put(`/survey/${id}/publish`)
}

export function closeSurvey(id) {
  return put(`/survey/${id}/close`)
}

export function getPublicSurvey(id) {
  return get(`/survey/public/${id}`)
}
