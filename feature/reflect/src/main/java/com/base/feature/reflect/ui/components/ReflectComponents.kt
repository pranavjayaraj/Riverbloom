package com.base.feature.reflect.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.base.core.designsystem.PillChip
import com.base.core.designsystem.RiverbloomColors
import com.base.core.designsystem.RiverbloomShapes
import com.base.core.designsystem.RiverbloomType
import com.base.model.domain.model.Insight

/** One stat tile in the Insights stat row: a big number over a small label. */
@Composable
fun StatTile(
    value: String,
    label: String,
    background: Color,
    valueColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(RiverbloomShapes.statTile)
            .background(background)
            .padding(start = 14.dp, top = 14.dp, end = 14.dp, bottom = 12.dp),
    ) {
        Text(value, style = RiverbloomType.statNumber, color = valueColor)
        Text(
            label,
            style = RiverbloomType.statSub,
            color = labelColor,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** The coral "try tonight / try tomorrow" nudge box inside an insight card. */
@Composable
fun NudgeBox(label: String, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RiverbloomShapes.nudge)
            .background(RiverbloomColors.CoralWash)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = RiverbloomType.tag,
            color = RiverbloomColors.CoralText,
            modifier = Modifier.padding(top = 2.dp),
        )
        Text(
            text = text,
            style = RiverbloomType.nudgeBody,
            color = RiverbloomColors.CoralInk,
        )
    }
}

/**
 * One reflection card: a tag chip, a serif headline, a warm body, and the coral nudge box.
 * [background] alternates white / sage-mist across the list.
 */
@Composable
fun InsightCard(
    insight: Insight,
    background: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(background)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PillChip(
            text = insight.tag,
            textColor = RiverbloomColors.DeepTeal,
            background = if (background == RiverbloomColors.SageMist) RiverbloomColors.WarmOffWhite else RiverbloomColors.SageMist,
        )
        Text(
            text = insight.headline,
            style = RiverbloomType.insightHeadline,
            color = RiverbloomColors.DeepTeal,
        )
        Text(
            text = insight.body,
            style = RiverbloomType.cardBody,
            color = RiverbloomColors.InkSoft,
        )
        NudgeBox(label = insight.nudgeLabel, text = insight.nudge)
    }
}

/** A footer disclaimer line, centered and faint. */
@Composable
fun FooterNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = RiverbloomType.caption,
        color = RiverbloomColors.InkFaint,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}
