package com.example.ui.components

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.Direction
import com.example.game.GameMode
import com.example.game.GamePhase
import com.example.game.GameState
import com.example.game.GridPoint
import com.example.ui.theme.ArenaPalette
import com.example.ui.theme.LocalArenaPalette
import com.example.ui.theme.MonoFontFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

@Composable
fun SnakeBoardCanvas(
  state: GameState,
  mode: GameMode,
  showGridLines: Boolean,
  onSwipeDirection: (Direction) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalArenaPalette.current
  val textMeasurer = rememberTextMeasurer()
  val boardDesc = stringResource(R.string.cd_board)

  // High-frequency frame clock only advances live animations
  var nowMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
  LaunchedEffect(state.phase, state.particles.isNotEmpty(), state.floatingScores.isNotEmpty()) {
    val needsLoop = state.phase == GamePhase.PLAYING ||
      state.particles.isNotEmpty() ||
      state.floatingScores.isNotEmpty() ||
      state.crashTimeMs > 0L
    if (needsLoop) {
      while (true) {
        withFrameNanos {
          nowMs = SystemClock.elapsedRealtime()
        }
      }
    } else {
      nowMs = SystemClock.elapsedRealtime()
    }
  }

  // Subtle screen shake offset on crash
  val crashElapsed = if (state.phase == GamePhase.GAME_OVER && state.crashTimeMs > 0L) {
    (nowMs - state.crashTimeMs).coerceAtLeast(0L)
  } else {
    1000L
  }
  val shakeFactor = if (crashElapsed < 360L) (1f - crashElapsed / 360f) else 0f
  val shakeX = if (shakeFactor > 0f) sin(crashElapsed * 0.085f) * 10f * shakeFactor else 0f
  val shakeY = if (shakeFactor > 0f) cos(crashElapsed * 0.11f) * 6f * shakeFactor else 0f

  // Subtle border pulse on apple catch
  val eatElapsed = if (state.eatFlashTimeMs > 0L) (nowMs - state.eatFlashTimeMs).coerceAtLeast(0L) else 1000L
  val eatPulse = if (eatElapsed < 280L) 1f - eatElapsed / 280f else 0f
  val activeBorderColor = lerp(palette.boardBorder, palette.accent, eatPulse * 0.85f)
  val boardShape = RoundedCornerShape(if (palette.isPixelStyle) 10.dp else 22.dp)

  Box(
    modifier = modifier
      .aspectRatio(1f)
      .shadow(
        elevation = if (palette.isLight) 4.dp else 14.dp,
        shape = boardShape,
        ambientColor = palette.boardBorderGlow,
        spotColor = palette.boardBorderGlow,
      )
      .clip(boardShape)
      .border(
        width = if (eatPulse > 0f) 2.5.dp else 1.5.dp,
        color = activeBorderColor,
        shape = boardShape,
      )
      .semantics { contentDescription = boardDesc }
      .testTag("snake_board_canvas")
      .pointerInput(state.phase) {
        if (state.phase != GamePhase.PLAYING) return@pointerInput
        var accX = 0f
        var accY = 0f
        var triggered = false
        val thresholdPx = 22.dp.toPx()

        detectDragGestures(
          onDragStart = {
            accX = 0f
            accY = 0f
            triggered = false
          },
          onDragEnd = {
            accX = 0f
            accY = 0f
            triggered = false
          },
          onDragCancel = {
            accX = 0f
            accY = 0f
            triggered = false
          },
          onDrag = { change, dragAmount ->
            change.consume()
            accX += dragAmount.x
            accY += dragAmount.y
            val dist = hypot(accX, accY)
            if (dist >= thresholdPx) {
              val dir = if (abs(accX) > abs(accY)) {
                if (accX > 0f) Direction.RIGHT else Direction.LEFT
              } else {
                if (accY > 0f) Direction.DOWN else Direction.UP
              }
              onSwipeDirection(dir)
              // Reset accumulator so players can chain turns in one continuous swipe
              accX = 0f
              accY = 0f
              triggered = true
            } else if (triggered && dist < thresholdPx * 0.5f) {
              triggered = false
            }
          },
        )
      },
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
      translate(left = shakeX, top = shakeY) {
        val grid = state.gridSize
        val cell = min(size.width, size.height) / grid
        val boardPx = cell * grid
        val originX = (size.width - boardPx) / 2f
        val originY = (size.height - boardPx) / 2f

        translate(left = originX, top = originY) {
          drawArenaBackground(
            palette = palette,
            grid = grid,
            cell = cell,
            boardPx = boardPx,
            showGridLines = showGridLines,
            isWrapMode = mode == GameMode.WRAP,
          )

          drawObstacles(palette, state.obstacles, cell)

          drawApple(
            palette = palette,
            apple = state.apple,
            cell = cell,
            nowMs = nowMs,
          )

          state.bonusFruit?.let { bonus ->
            val fraction = bonus.remainingFraction(nowMs)
            if (fraction > 0f) {
              drawBonusFruit(
                palette = palette,
                position = bonus.position,
                fraction = fraction,
                cell = cell,
                nowMs = nowMs,
              )
            }
          }

          val interp = if (state.phase == GamePhase.PLAYING && state.lastTickTimeMs > 0L && state.tickMs > 0L) {
            ((nowMs - state.lastTickTimeMs).toFloat() / state.tickMs.toFloat()).coerceIn(0f, 1f)
          } else {
            1f
          }

          drawSnake(
            palette = palette,
            state = state,
            interp = interp,
            cell = cell,
            nowMs = nowMs,
            isWrapMode = mode == GameMode.WRAP,
          )

          drawParticles(
            palette = palette,
            state = state,
            cell = cell,
            nowMs = nowMs,
          )

          drawFloatingScores(
            palette = palette,
            state = state,
            cell = cell,
            nowMs = nowMs,
            textMeasurer = textMeasurer,
          )
        }
      }
    }
  }
}

private fun DrawScope.drawArenaBackground(
  palette: ArenaPalette,
  grid: Int,
  cell: Float,
  boardPx: Float,
  showGridLines: Boolean,
  isWrapMode: Boolean,
) {
  drawRect(
    color = palette.boardBackground,
    size = Size(boardPx, boardPx),
  )

  // Subtle checkerboard tiles for effortless spatial tracking
  for (y in 0 until grid) {
    for (x in 0 until grid) {
      if ((x + y) % 2 == 1) {
        drawRect(
          color = palette.boardTileAlt,
          topLeft = Offset(x * cell, y * cell),
          size = Size(cell, cell),
        )
      }
    }
  }

  if (showGridLines) {
    for (i in 1 until grid) {
      val pos = i * cell
      drawLine(
        color = palette.boardGridLine.copy(alpha = 0.55f),
        start = Offset(pos, 0f),
        end = Offset(pos, boardPx),
        strokeWidth = 1f,
      )
      drawLine(
        color = palette.boardGridLine.copy(alpha = 0.55f),
        start = Offset(0f, pos),
        end = Offset(boardPx, pos),
        strokeWidth = 1f,
      )
    }
  }

  if (isWrapMode) {
    drawRect(
      color = palette.accent.copy(alpha = 0.35f),
      topLeft = Offset(2f, 2f),
      size = Size(boardPx - 4f, boardPx - 4f),
      style = Stroke(
        width = 3f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(cell * 0.45f, cell * 0.3f), 0f),
      ),
    )
  }
}

private fun DrawScope.drawObstacles(
  palette: ArenaPalette,
  obstacles: Set<GridPoint>,
  cell: Float,
) {
  val pad = cell * 0.08f
  val corner = CornerRadius(cell * (if (palette.isPixelStyle) 0.08f else 0.24f))
  for (pt in obstacles) {
    val left = pt.x * cell + pad
    val top = pt.y * cell + pad
    val side = cell - pad * 2f
    drawRoundRect(
      color = palette.obstacleFill,
      topLeft = Offset(left, top),
      size = Size(side, side),
      cornerRadius = corner,
    )
    drawRoundRect(
      color = palette.obstacleEdge,
      topLeft = Offset(left, top),
      size = Size(side, side),
      cornerRadius = corner,
      style = Stroke(width = cell * 0.07f),
    )
    // Inner bevel shine
    drawLine(
      color = Color.White.copy(alpha = 0.14f),
      start = Offset(left + side * 0.22f, top + side * 0.22f),
      end = Offset(left + side * 0.78f, top + side * 0.22f),
      strokeWidth = cell * 0.06f,
      cap = StrokeCap.Round,
    )
  }
}

private fun DrawScope.drawApple(
  palette: ArenaPalette,
  apple: GridPoint,
  cell: Float,
  nowMs: Long,
) {
  val pulse = 1f + 0.07f * sin(nowMs * 0.0065f)
  val cx = (apple.x + 0.5f) * cell
  val cy = (apple.y + 0.5f) * cell
  val r = cell * 0.36f * pulse

  if (palette.isPixelStyle) {
    val block = cell * 0.24f
    val ox = cx - block * 1.5f
    val oy = cy - block * 1.5f
    drawRect(palette.apple, Offset(ox + block, oy), Size(block, block))
    drawRect(palette.apple, Offset(ox, oy + block), Size(block, block))
    drawRect(palette.apple, Offset(ox + block * 2f, oy + block), Size(block, block))
    drawRect(palette.apple, Offset(ox + block, oy + block * 2f), Size(block, block))
    drawRect(palette.appleHighlight, Offset(ox + block, oy + block), Size(block * 0.6f, block * 0.6f))
    return
  }

  // Soft outer glow
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(palette.apple.copy(alpha = 0.42f), Color.Transparent),
      center = Offset(cx, cy),
      radius = cell * 0.85f * pulse,
    ),
    radius = cell * 0.85f * pulse,
    center = Offset(cx, cy),
  )

  // Apple body
  drawCircle(
    color = palette.apple,
    radius = r,
    center = Offset(cx, cy + cell * 0.04f),
  )

  // Glossy specular dot
  drawCircle(
    color = palette.appleHighlight.copy(alpha = 0.85f),
    radius = r * 0.28f,
    center = Offset(cx - r * 0.30f, cy - r * 0.20f),
  )

  // Tiny leaf
  val leafPath = Path().apply {
    moveTo(cx, cy - r * 0.72f)
    quadraticTo(cx + r * 0.55f, cy - r * 1.15f, cx + r * 0.78f, cy - r * 0.65f)
    quadraticTo(cx + r * 0.35f, cy - r * 0.42f, cx, cy - r * 0.72f)
    close()
  }
  drawPath(leafPath, color = palette.appleLeaf)
}

private fun DrawScope.drawBonusFruit(
  palette: ArenaPalette,
  position: GridPoint,
  fraction: Float,
  cell: Float,
  nowMs: Long,
) {
  val cx = (position.x + 0.5f) * cell
  val cy = (position.y + 0.5f) * cell
  val pulse = 1f + 0.1f * sin(nowMs * 0.011f)
  val r = cell * 0.34f * pulse

  // Golden glow halo
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(palette.bonusGlow, Color.Transparent),
      center = Offset(cx, cy),
      radius = cell * 1.05f,
    ),
    radius = cell * 1.05f,
    center = Offset(cx, cy),
  )

  // Countdown ring
  val ringSize = cell * 0.96f
  drawArc(
    color = palette.bonusFruit.copy(alpha = 0.22f),
    startAngle = -90f,
    sweepAngle = 360f,
    useCenter = false,
    topLeft = Offset(cx - ringSize / 2f, cy - ringSize / 2f),
    size = Size(ringSize, ringSize),
    style = Stroke(width = cell * 0.07f),
  )
  drawArc(
    color = palette.bonusFruit,
    startAngle = -90f,
    sweepAngle = 360f * fraction,
    useCenter = false,
    topLeft = Offset(cx - ringSize / 2f, cy - ringSize / 2f),
    size = Size(ringSize, ringSize),
    style = Stroke(width = cell * 0.085f, cap = StrokeCap.Round),
  )

  // Rotating 4-point star gem
  val rot = (nowMs % 3000L) / 3000f * (2f * PI.toFloat())
  val star = Path().apply {
    val points = 8
    for (i in 0 until points) {
      val rad = if (i % 2 == 0) r * 1.15f else r * 0.48f
      val angle = rot + i * (PI.toFloat() / 4f)
      val px = cx + cos(angle) * rad
      val py = cy + sin(angle) * rad
      if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
  }
  drawPath(star, color = palette.bonusFruit)
  drawCircle(Color.White.copy(alpha = 0.7f), radius = r * 0.24f, center = Offset(cx, cy))
}

private fun DrawScope.drawSnake(
  palette: ArenaPalette,
  state: GameState,
  interp: Float,
  cell: Float,
  nowMs: Long,
  isWrapMode: Boolean,
) {
  val curr = state.snake
  val prev = state.previousSnake
  if (curr.isEmpty()) return

  val interpolatedCenters = List(curr.size) { idx ->
    val target = curr[idx]
    val from = prev.getOrElse(idx) { prev.lastOrNull() ?: target }
    val dx = target.x - from.x
    val dy = target.y - from.y

    // Avoid teleport streak across screen when wrapping edges
    val isWrapJump = isWrapMode && (abs(dx) > 1 || abs(dy) > 1)
    if (isWrapJump || state.phase != GamePhase.PLAYING) {
      Offset((target.x + 0.5f) * cell, (target.y + 0.5f) * cell)
    } else {
      Offset(
        ((from.x + dx * interp) + 0.5f) * cell,
        ((from.y + dy * interp) + 0.5f) * cell,
      )
    }
  }

  val count = interpolatedCenters.size

  if (palette.isPixelStyle) {
    val segSize = cell * 0.84f
    val half = segSize / 2f
    for (i in count - 1 downTo 0) {
      val center = interpolatedCenters[i]
      val t = if (count > 1) i.toFloat() / (count - 1).toFloat() else 0f
      val color = if (i == 0) palette.snakeHead else lerp(palette.snakeBodyStart, palette.snakeBodyEnd, t)
      drawRoundRect(
        color = color,
        topLeft = Offset(center.x - half, center.y - half),
        size = Size(segSize, segSize),
        cornerRadius = CornerRadius(cell * 0.1f),
      )
    }
    drawSnakeEyes(palette, interpolatedCenters.first(), state.direction, cell)
    return
  }

  // Smooth connected glowing body from tail to head
  for (i in count - 1 downTo 1) {
    val p1 = interpolatedCenters[i]
    val p2 = interpolatedCenters[i - 1]
    val t = i.toFloat() / count.toFloat()
    val segColor = lerp(palette.snakeBodyStart, palette.snakeBodyEnd, t)
    val taper = 1f - (t * 0.28f)
    val strokeW = cell * 0.80f * taper

    // Only draw connector if segments are adjacent (no wrap jump line)
    val dist = hypot(p2.x - p1.x, p2.y - p1.y)
    if (dist <= cell * 1.6f) {
      drawLine(
        color = segColor,
        start = p1,
        end = p2,
        strokeWidth = strokeW,
        cap = StrokeCap.Round,
      )
      // Subtle specular spine highlight
      drawLine(
        color = palette.snakeHighlight.copy(alpha = 0.28f * (1f - t * 0.5f)),
        start = Offset(p1.x, p1.y - strokeW * 0.18f),
        end = Offset(p2.x, p2.y - strokeW * 0.18f),
        strokeWidth = strokeW * 0.22f,
        cap = StrokeCap.Round,
      )
    } else {
      drawCircle(color = segColor, radius = strokeW / 2f, center = p1)
    }
  }

  // Draw head with subtle animated tongue flick
  val head = interpolatedCenters.first()
  if (state.phase == GamePhase.PLAYING && nowMs in state.tongueFlickTimeMs..(state.tongueFlickTimeMs + 260L)) {
    drawTongue(head, state.direction, cell)
  }

  // Soft head aura
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(palette.snakeHead.copy(alpha = 0.35f), Color.Transparent),
      center = head,
      radius = cell * 0.72f,
    ),
    radius = cell * 0.72f,
    center = head,
  )

  drawCircle(
    color = palette.snakeHead,
    radius = cell * 0.44f,
    center = head,
  )

  drawSnakeEyes(palette, head, state.direction, cell)
}

private fun DrawScope.drawTongue(head: Offset, dir: Direction, cell: Float) {
  val fx = dir.dx.toFloat()
  val fy = dir.dy.toFloat()
  val px = -fy
  val py = fx
  val base = Offset(head.x + fx * cell * 0.4f, head.y + fy * cell * 0.4f)
  val tip = Offset(head.x + fx * cell * 0.68f, head.y + fy * cell * 0.68f)
  val fork1 = Offset(tip.x + fx * cell * 0.12f + px * cell * 0.09f, tip.y + fy * cell * 0.12f + py * cell * 0.09f)
  val fork2 = Offset(tip.x + fx * cell * 0.12f - px * cell * 0.09f, tip.y + fy * cell * 0.12f - py * cell * 0.09f)
  val color = Color(0xFFFF5E73)
  drawLine(color, base, tip, strokeWidth = cell * 0.06f, cap = StrokeCap.Round)
  drawLine(color, tip, fork1, strokeWidth = cell * 0.045f, cap = StrokeCap.Round)
  drawLine(color, tip, fork2, strokeWidth = cell * 0.045f, cap = StrokeCap.Round)
}

private fun DrawScope.drawSnakeEyes(
  palette: ArenaPalette,
  head: Offset,
  dir: Direction,
  cell: Float,
) {
  val fx = dir.dx.toFloat()
  val fy = dir.dy.toFloat()
  val px = -fy
  val py = fx

  val forwardOffset = cell * 0.14f
  val sideOffset = cell * 0.18f
  val eyeRadius = cell * 0.105f
  val pupilRadius = cell * 0.052f

  val leftEye = Offset(
    head.x + fx * forwardOffset + px * sideOffset,
    head.y + fy * forwardOffset + py * sideOffset,
  )
  val rightEye = Offset(
    head.x + fx * forwardOffset - px * sideOffset,
    head.y + fy * forwardOffset - py * sideOffset,
  )

  drawCircle(palette.snakeEye, radius = eyeRadius, center = leftEye)
  drawCircle(palette.snakeEye, radius = eyeRadius, center = rightEye)
  drawCircle(
    palette.snakePupil,
    radius = pupilRadius,
    center = Offset(leftEye.x + fx * cell * 0.025f, leftEye.y + fy * cell * 0.025f),
  )
  drawCircle(
    palette.snakePupil,
    radius = pupilRadius,
    center = Offset(rightEye.x + fx * cell * 0.025f, rightEye.y + fy * cell * 0.025f),
  )
}

private fun DrawScope.drawParticles(
  palette: ArenaPalette,
  state: GameState,
  cell: Float,
  nowMs: Long,
) {
  for (p in state.particles) {
    val t = ((nowMs - p.spawnTimeMs).toFloat() / p.durationMs.toFloat())
    if (t !in 0f..1f) continue
    val ease = 1f - (1f - t) * (1f - t)
    val px = (p.startX + p.vx * ease * 0.9f) * cell
    val py = (p.startY + p.vy * ease * 0.9f) * cell
    val baseColor = when {
      p.isCrash -> palette.snakeHead
      p.isBonus -> palette.bonusFruit
      else -> palette.apple
    }
    drawCircle(
      color = baseColor.copy(alpha = (1f - t).coerceIn(0f, 1f)),
      radius = p.radius * cell * (1f - t * 0.5f),
      center = Offset(px, py),
    )
  }
}

private fun DrawScope.drawFloatingScores(
  palette: ArenaPalette,
  state: GameState,
  cell: Float,
  nowMs: Long,
  textMeasurer: androidx.compose.ui.text.TextMeasurer,
) {
  for (popup in state.floatingScores) {
    val t = ((nowMs - popup.spawnTimeMs).toFloat() / popup.durationMs.toFloat())
    if (t !in 0f..1f) continue
    val alpha = if (t < 0.7f) 1f else (1f - (t - 0.7f) / 0.3f).coerceIn(0f, 1f)
    val rise = t * cell * 1.4f
    val color = (if (popup.isBonus) palette.bonusFruit else palette.onSurface).copy(alpha = alpha)
    val style = TextStyle(
      fontFamily = MonoFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = if (popup.isBonus) 16.sp else 13.sp,
      color = color,
    )
    val measured = textMeasurer.measure(popup.text, style)
    val x = (popup.gridX * cell - measured.size.width / 2f)
      .coerceIn(4f, size.width - measured.size.width - 4f)
    val y = (popup.gridY * cell - rise - measured.size.height / 2f)
      .coerceIn(4f, size.height - measured.size.height - 4f)
    drawText(
      textLayoutResult = measured,
      topLeft = Offset(x, y),
    )
  }
}
