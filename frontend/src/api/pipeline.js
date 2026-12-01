import request from '../utils/request'

export function runPipeline() {
  return request({
    url: '/pipeline/run',
    method: 'post',
    timeout: 120000
  })
}
