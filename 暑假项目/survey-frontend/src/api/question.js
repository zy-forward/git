import { get, post, del } from './request'

export function batchSaveQuestions(data) {
  return post('/question/batch', data)
}

export function getQuestions(surveyId) {
  return get(`/question/survey/${surveyId}`)
}

export function deleteQuestion(id) {
  return del(`/question/${id}`)
}
