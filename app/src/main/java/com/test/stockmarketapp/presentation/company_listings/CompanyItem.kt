package com.test.stockmarketapp.presentation.company_listings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.test.stockmarketapp.domain.model.CompanyListing
import com.test.stockmarketapp.ui.theme.Muted

@Composable
fun CompanyItem(company: CompanyListing, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colors.surface)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(width = 68.dp, height = 44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colors.primary.copy(alpha = 0.16f)),
            Alignment.Center
        ) {
            Text(
                company.symbol, color = MaterialTheme.colors.primary, fontSize = 13.sp,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Column(Modifier.padding(start = 14.dp)) {
            Text(company.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(company.exchange, color = Muted, fontSize = 13.sp)
        }
    }
}
