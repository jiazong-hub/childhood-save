// Fixed portrait design canvas. The real viewport only chooses this uniform scale;
// it must never change the internal layout coordinates of the game.
export const STAGE_WIDTH = 390;
export const STAGE_HEIGHT = 844;

export function fitStageScale(availableWidth, availableHeight) {
  if (!(availableWidth > 0) || !(availableHeight > 0)) return 0;
  return Math.min(availableWidth / STAGE_WIDTH, availableHeight / STAGE_HEIGHT);
}
