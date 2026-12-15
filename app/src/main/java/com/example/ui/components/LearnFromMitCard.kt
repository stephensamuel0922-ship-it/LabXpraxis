package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Navy900

// MIT Brand & Cardinal Aesthetic Palette
private val MitCardinalRed = Color(0xFFA31F34) // Official MIT Cardinal Red
private val MitDarkBurgundy = Color(0xFF6B0F1E)
private val MitDarkSlate = Color(0xFF0F172A)
private val MitSteelGray = Color(0xFF8A99AD)
private val MitGoldAccent = Color(0xFFF59E0B)

/**
 * Safely launches a web URL in an external browser with offline feedback fallback.
 */
fun openWebUrl(context: Context, url: String) {
  try {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
  } catch (e: Exception) {
    Toast.makeText(
      context,
      "Cannot open browser. Please check your internet connection and browser app.",
      Toast.LENGTH_LONG
    ).show()
  }
}

/**
 * Procedurally draws the iconic MIT geometric logo bars.
 * The MIT mark consists of 7 vertical bars of varying heights forming the M-I-T letterforms.
 */
@Composable
fun MitLogoMark(
  modifier: Modifier = Modifier,
  barColor: Color = MitCardinalRed
) {
  Canvas(
    modifier = modifier
      .size(width = 38.dp, height = 24.dp)
      .testTag("mit_logo_mark")
  ) {
    val w = size.width
    val h = size.height
    val barW = w / 9f
    val corner = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())

    // "M": Bar 1 (full), Bar 2 (short bottom), Bar 3 (full)
    // Bar 1 (M left)
    drawRoundRect(
      color = barColor,
      topLeft = Offset(0f, 0f),
      size = Size(barW, h),
      cornerRadius = corner
    )
    // Bar 2 (M center short)
    drawRoundRect(
      color = barColor,
      topLeft = Offset(barW * 1.35f, h * 0.45f),
      size = Size(barW, h * 0.55f),
      cornerRadius = corner
    )
    // Bar 3 (M right)
    drawRoundRect(
      color = barColor,
      topLeft = Offset(barW * 2.7f, 0f),
      size = Size(barW, h),
      cornerRadius = corner
    )

    // "I": Bar 4 (full tall)
    drawRoundRect(
      color = barColor,
      topLeft = Offset(barW * 4.4f, 0f),
      size = Size(barW, h),
      cornerRadius = corner
    )

    // "T": Bar 5 (short left roof), Bar 6 (central stem), Bar 7 (short right roof)
    // T top bar
    drawRoundRect(
      color = barColor,
      topLeft = Offset(barW * 6.0f, 0f),
      size = Size(barW * 3.0f, h * 0.28f),
      cornerRadius = corner
    )
    // T stem
    drawRoundRect(
      color = barColor,
      topLeft = Offset(barW * 7.0f, h * 0.28f),
      size = Size(barW, h * 0.72f),
      cornerRadius = corner
    )
  }
}

/**
 * Dedicated Section wrapper: "Learn From MIT - Free".
 */
@Composable
fun LearnFromMitSection(
  modifier: Modifier = Modifier,
  experimentTitle: String? = null,
  departmentName: String? = null
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("learn_from_mit_section")
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(bottom = 8.dp)
    ) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(MitCardinalRed)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "LEARN FROM MIT - FREE",
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          color = MitCardinalRed,
          letterSpacing = 1.sp,
          fontSize = 11.sp
        )
      )
      Spacer(modifier = Modifier.width(6.dp))
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(4.dp))
          .background(Color(0xFFDCFCE7))
          .padding(horizontal = 6.dp, vertical = 2.dp)
      ) {
        Text(
          text = "100% FREE",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF15803D),
            fontSize = 9.sp
          )
        )
      }
    }

    LearnFromMitCard(
      experimentTitle = experimentTitle,
      departmentName = departmentName
    )
  }
}

/**
 * High-fidelity, branded card connecting students with MIT OpenCourseWare resources.
 *
 * Implements:
 * - MIT Logo styling
 * - "Free Resources from MIT OpenCourseWare" disclaimer
 * - "Want to go deeper? Learn the real science behind this experiment for FREE from MIT."
 * - Primary CTA: "Visit MIT OpenCourseWare" -> https://ocw.mit.edu/
 * - 3 Quick Links:
 *   1. "MIT Physics" -> https://ocw.mit.edu/search/?q=physics
 *   2. "MIT Biology / Chemistry" -> https://ocw.mit.edu/search/?q=biology
 *   3. "MIT Computer Science / AI" -> https://ocw.mit.edu/search/?q=computer+science
 * - Offline note: "MIT OCW is free, no certificate needed to learn. You need internet to open it."
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearnFromMitCard(
  modifier: Modifier = Modifier,
  experimentTitle: String? = null,
  departmentName: String? = null,
  compact: Boolean = false
) {
  val context = LocalContext.current

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("learn_from_mit_card"),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column {
      // 1. Header Banner with MIT styling gradient
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.linearGradient(
              colors = listOf(
                MitDarkSlate,
                MitDarkBurgundy,
                MitCardinalRed
              )
            )
          )
          .padding(horizontal = 16.dp, vertical = 14.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            // MIT Logo mark
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
              MitLogoMark(barColor = MitCardinalRed)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "MIT",
                  fontFamily = FontFamily.SansSerif,
                  fontWeight = FontWeight.Black,
                  color = Color.White,
                  fontSize = 17.sp,
                  letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = "OPENCOURSEWARE",
                  fontFamily = FontFamily.SansSerif,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFE2E8F0),
                  fontSize = 11.sp,
                  letterSpacing = 0.5.sp
                )
              }
              Text(
                text = "Free Resources from MIT OpenCourseWare",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = Color(0xFFCBD5E1),
                  fontWeight = FontWeight.Medium,
                  fontSize = 10.sp
                )
              )
            }
          }

          // OpenCourseWare seal chip
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(Color.White.copy(alpha = 0.18f))
              .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = "FREE OCW",
              color = Color.White,
              fontWeight = FontWeight.Black,
              fontSize = 9.sp
            )
          }
        }
      }

      // 2. Body Content
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp)
      ) {
        // Main Hook Title
        Text(
          text = "Want to go deeper? Learn the real science behind this experiment for FREE from MIT.",
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A),
            lineHeight = 22.sp,
            fontSize = if (compact) 14.sp else 15.sp
          ),
          modifier = Modifier.testTag("mit_card_headline")
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Explanatory Text
        Text(
          text = if (experimentTitle != null) {
            "Master the underlying university-level theory for \"$experimentTitle\" with full lecture notes, video classes, problem sets, and syllabi from world-leading MIT faculty."
          } else {
            "Access complete lecture notes, syllabi, assignments, and video lectures from undergraduate and graduate MIT science and engineering courses—completely gratis."
          },
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color(0xFF475569),
            fontSize = 11.5.sp,
            lineHeight = 16.sp
          )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Primary CTA Button: "Visit MIT OpenCourseWare"
        Button(
          onClick = {
            openWebUrl(context, "https://ocw.mit.edu/")
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("visit_mit_ocw_button"),
          colors = ButtonDefaults.buttonColors(
            containerColor = MitCardinalRed,
            contentColor = Color.White
          ),
          shape = RoundedCornerShape(10.dp),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
        ) {
          Icon(
            imageVector = Icons.Default.School,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Visit MIT OpenCourseWare",
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp
          )
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = "Opens external site",
            modifier = Modifier.size(14.dp)
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. Quick Links Header
        Text(
          text = "EXPLORE BY SUBJECT:",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            fontSize = 9.5.sp,
            letterSpacing = 0.5.sp
          )
        )

        Spacer(modifier = Modifier.height(6.dp))

        // 3 Quick Link Buttons
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          // 1. MIT Physics
          MitQuickLinkChip(
            label = "MIT Physics",
            icon = Icons.Default.Bolt,
            accentColor = Color(0xFF2563EB),
            onClick = {
              openWebUrl(context, "https://ocw.mit.edu/search/?q=physics")
            },
            testTag = "mit_quick_physics"
          )

          // 2. MIT Biology / Chemistry
          MitQuickLinkChip(
            label = "MIT Biology / Chemistry",
            icon = Icons.Default.Science,
            accentColor = Color(0xFF0D9488),
            onClick = {
              openWebUrl(context, "https://ocw.mit.edu/search/?q=biology")
            },
            testTag = "mit_quick_bio_chem"
          )

          // 3. MIT Computer Science / AI
          MitQuickLinkChip(
            label = "MIT Computer Science / AI",
            icon = Icons.Default.Computer,
            accentColor = Color(0xFF7C3AED),
            onClick = {
              openWebUrl(context, "https://ocw.mit.edu/search/?q=computer+science")
            },
            testTag = "mit_quick_cs_ai"
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 5. Online learning note & Internet requirement
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
            .padding(10.dp)
            .testTag("mit_online_note_box")
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Wifi,
              contentDescription = "Internet required",
              tint = Color(0xFF0284C7),
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "MIT OCW is free, no certificate needed to learn. You need internet to open it.",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF334155),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 6. Non-affiliation legal clarity disclaimer
        Text(
          text = "Scientia Lab provides independent simulations. MIT OpenCourseWare materials are published under MIT Creative Commons. Scientia Lab is an independent project and is not affiliated with or endorsed by MIT.",
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color(0xFF94A3B8),
            fontSize = 9.sp,
            lineHeight = 13.sp
          )
        )
      }
    }
  }
}

/**
 * Tactile quick-link chip with 48dp minimum interactive touch target.
 */
@Composable
private fun MitQuickLinkChip(
  label: String,
  icon: ImageVector,
  accentColor: Color,
  onClick: () -> Unit,
  testTag: String
) {
  Surface(
    onClick = onClick,
    modifier = Modifier.testTag(testTag),
    shape = RoundedCornerShape(8.dp),
    color = Color(0xFFF1F5F9),
    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(14.dp)
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          color = Color(0xFF1E293B),
          fontSize = 11.sp
        )
      )
      Spacer(modifier = Modifier.width(4.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
        contentDescription = "Opens link",
        tint = Color(0xFF64748B),
        modifier = Modifier.size(11.dp)
      )
    }
  }
}
