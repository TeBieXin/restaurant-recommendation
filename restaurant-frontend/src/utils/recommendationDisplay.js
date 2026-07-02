/**
 * 后端推荐 score 多为较小数值（协同过滤计数、或 sales*0.01），
 * 若用 score/50 再四舍五入，会几乎全部落在 1 星。
 * 用菜品 ID 与原始分数混合哈希，得到 1–5 的「伪随机」展示星数（不同菜不同，同一菜相对稳定）。
 */
export function recommendationDisplayScore(dishId, rawScore) {
  const id = Number(dishId) || 0
  const s =
    rawScore != null && Number.isFinite(Number(rawScore)) ? Number(rawScore) : 0
  let h = Math.imul(id, 0x9e3779b9) ^ Math.imul(Math.floor(s * 1000) | 0, 0x85ebca6b)
  h = h ^ (h >>> 16)
  h = Math.imul(h, 0x7feb352d)
  h = h ^ (h >>> 15)
  const u = h >>> 0
  return (u % 5) + 1
}
