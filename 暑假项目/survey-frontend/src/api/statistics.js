import { get } from './request'

export function getStatistics(surveyId) {
  return get(`/statistics/${surveyId}`)
}

export function getOverview() {
  return get('/statistics/overview')
}

export function exportStatistics(surveyId) {
  return get(`/statistics/${surveyId}/export`)
}

export function exportAnswers(surveyId) {
  return get(`/export/${surveyId}/answers`)
}
