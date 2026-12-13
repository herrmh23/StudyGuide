package com.example.studyguide.components

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun PdfViewer(filePath: String) {

    var currentPage by rememberSaveable(filePath) {
        mutableIntStateOf(0)
    }

    var pageCount by remember(filePath) {
        mutableIntStateOf(0)
    }

    var bitmap by remember(filePath) {
        mutableStateOf<Bitmap?>(null)
    }

    var isLoading by remember(filePath) {
        mutableStateOf(true)
    }

    var error by remember(filePath) {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(filePath, currentPage) {

        isLoading = true
        error = null
        bitmap = null

        try {
            val result = withContext(Dispatchers.IO) {

                val descriptor = ParcelFileDescriptor.open(
                    File(filePath),
                    ParcelFileDescriptor.MODE_READ_ONLY
                )

                val renderer = try {
                    PdfRenderer(descriptor)
                } catch (e: Exception) {
                    descriptor.close()
                    throw e
                }

                renderer.use { pdf ->

                    require(pdf.pageCount > 0)

                    val pageIndex = currentPage.coerceIn(
                        0, pdf.pageCount - 1
                    )

                    pdf.openPage(pageIndex).use { page ->

                        val scale = minOf(
                            1600f / page.width,
                            2200f / page.height,
                            2f
                        )

                        val pageBitmap = Bitmap.createBitmap(
                            (page.width * scale)
                                .toInt().coerceAtLeast(1),
                            (page.height * scale)
                                .toInt().coerceAtLeast(1),
                            Bitmap.Config.ARGB_8888
                        )

                        pageBitmap.eraseColor(Color.WHITE)

                        page.render(
                            pageBitmap,
                            null,
                            null,
                            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                        )

                        Pair(pageBitmap, pdf.pageCount)
                    }
                }
            }

            bitmap = result.first
            pageCount = result.second

            currentPage = currentPage.coerceIn(
                0, pageCount - 1
            )

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = "Unable to open PDF document."
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {

            when {
                isLoading -> {
                    CircularProgressIndicator()
                }

                error != null -> {
                    Text(
                        text = error.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                else -> {
                    bitmap?.let { pageBitmap ->

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(8.dp)
                        ) {
                            Image(
                                bitmap = pageBitmap.asImageBitmap(),
                                contentDescription =
                                    "Page ${currentPage + 1}",
                                modifier = Modifier.fillMaxWidth(),
                                contentScale = ContentScale.FillWidth
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            OutlinedButton(
                enabled = currentPage > 0 && !isLoading &&
                        error == null,
                onClick = { currentPage-- }
            ) {
                Text("Previous")
            }

            Text(
                text = if (pageCount > 0) {
                    "${currentPage + 1} / $pageCount"
                } else {
                    "—"
                }
            )

            OutlinedButton(
                enabled = currentPage < pageCount - 1 &&
                        !isLoading && error == null,
                onClick = { currentPage++ }
            ) {
                Text("Next")
            }
        }
    }
}