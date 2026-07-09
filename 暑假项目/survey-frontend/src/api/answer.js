import { get, post } from './request'

export function submitAnswer(data) {
  return post('/answer/submit', data)
}

export function getAnswerList(surveyId, page = 1, size = 10) {
  return get('/answer/list', { surveyId, page, size })
}

export function getAnswerDetail(id) {
  return get(`/answer/${id}`)
}
