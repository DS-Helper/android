package com.dshelper.app.presentation.help

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dshelper.app.R
import com.dshelper.app.presentation.common.DsButton
import com.dshelper.app.presentation.theme.Gray80
import com.dshelper.app.presentation.theme.White

@Composable
fun HelpCompleteScreen(
    onNavigateToHome: () -> Unit
) {
    Scaffold(containerColor = White) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 48.dp)
            ) {
                Text(
                    text = "도움 요청이 접수되었어요",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "헬퍼가 예약 내용을 확인한 후 확정 여부를 알려드릴게요.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Gray80),
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(12.dp))

                Image(
                    painter = painterResource(R.drawable.ic_help_complete),
                    contentDescription = "접수 완료",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth
                )
            }

            DsButton(
                text = "돌아가기",
                onClick = onNavigateToHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}
