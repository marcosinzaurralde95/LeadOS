package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ProjectBlueprint
import com.example.model.ProjectStatus
import com.example.model.ValidationResult
import com.example.ui.FactoryTab
import com.example.ui.MainViewModel
import com.example.ui.components.DependencyGraphView
import com.example.ui.components.SavedProjectsList
import com.example.ui.components.projectStatusColor
import com.example.ui.theme.*
import kotlinx.coroutines.delay

private val PROJECT_NAME_PATTERN = Regex("^[A-Za-z0-9_-]+$")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    blueprint: ProjectBlueprint,
    validationResult: ValidationResult,
    onNavigate: (FactoryTab) -> Unit
) {
    val savedBlueprints by viewModel.savedBlueprints.collectAsState()
    val astNode by viewModel.astNode.collectAsState()
    val executionPlan by viewModel.executionPlan.collectAsState()
    val focusManager = LocalFocusManager.current

    var nameInput by remember(blueprint.project.name) { mutableStateOf(blueprint.project.name) }
    var descriptionInput by remember(blueprint.project.description) { mutableStateOf(blueprint.project.description) }
    var statusInput by remember(blueprint.project.status) {
        mutableStateOf(ProjectStatus.fromValue(blueprint.project.status))
    }
    var statusMenuExpanded by remember { mutableStateOf(false) }
    var showSavedBanner by remember { mutableStateOf(false) }

    val trimmedName = nameInput.trim()
    val isNameEmpty = trimmedName.isEmpty()
    val isNamePatternValid = !isNameEmpty && PROJECT_NAME_PATTERN.matches(trimmedName)
    val isSavedInList = savedBlueprints.any {
        it.project.name == blueprint.project.name &&
            it.project.description == blueprint.project.description &&
            it.project.status == blueprint.project.status
    }
    val hasUnsavedChanges = trimmedName != blueprint.project.name ||
        descriptionInput.trim() != blueprint.project.description ||
        statusInput != ProjectStatus.fromValue(blueprint.project.status) ||
        !isSavedInList

    LaunchedEffect(showSavedBanner) {
        if (showSavedBanner) {
            delay(3000)
            showSavedBanner = false
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        // Hero Card
        item {
            Surface(
                color = Slate900,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate800),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PROJECT FACTORY",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanBright,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = blueprint.project.name,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                            listOf(DeepCyan, DeepViolet)
                                        )
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = blueprint.project.type.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            val heroStatus = ProjectStatus.fromValue(blueprint.project.status)
                            val heroStatusColor = projectStatusColor(heroStatus)
                            Surface(
                                color = heroStatusColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = heroStatus.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = heroStatusColor,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = blueprint.project.description.ifBlank {
                            "Declarative software blueprint compiled for AI-assisted engineering."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = Slate400
                    )

                    HorizontalDivider(color = Slate800, modifier = Modifier.padding(vertical = 4.dp))

                    // Quick Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onNavigate(FactoryTab.EDITOR) },
                            colors = ButtonDefaults.buttonColors(containerColor = Slate800, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("quick_edit_spec_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Spec", fontSize = 13.sp, maxLines = 1)
                        }

                        Button(
                            onClick = { onNavigate(FactoryTab.PLANNER) },
                            colors = ButtonDefaults.buttonColors(containerColor = Slate800, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("quick_plan_dag_button")
                        ) {
                            Icon(Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Plan DAG", fontSize = 13.sp, maxLines = 1)
                        }

                        Button(
                            onClick = {
                                viewModel.runGenerator()
                                onNavigate(FactoryTab.GENERATOR)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanBright, contentColor = Color.Black),
                            modifier = Modifier
                                .weight(1.2f)
                                .heightIn(min = 48.dp)
                                .testTag("quick_generate_button")
                        ) {
                            Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Generate", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Project Details Form Card
        item {
            Surface(
                color = Slate900,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (hasUnsavedChanges) CyanBright.copy(alpha = 0.5f) else Slate800
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = CyanBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.project_form_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Surface(
                            color = if (hasUnsavedChanges) AmberWarning.copy(alpha = 0.15f) else EmeraldSuccess.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (hasUnsavedChanges) "Unsaved" else "Saved Locally",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hasUnsavedChanges) AmberWarning else EmeraldLight,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            showSavedBanner = false
                        },
                        label = { Text(stringResource(R.string.project_name_label)) },
                        placeholder = { Text(stringResource(R.string.project_name_hint), color = Slate600) },
                        singleLine = true,
                        isError = !isNamePatternValid,
                        supportingText = {
                            when {
                                isNameEmpty -> Text(
                                    text = stringResource(R.string.project_name_error_empty),
                                    color = RoseError
                                )
                                !isNamePatternValid -> Text(
                                    text = stringResource(R.string.project_name_error_pattern),
                                    color = RoseError
                                )
                                else -> Text(
                                    text = stringResource(R.string.project_name_hint),
                                    color = Slate400
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanBright,
                            unfocusedBorderColor = Slate700,
                            errorBorderColor = RoseError,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = CyanBright,
                            unfocusedLabelColor = Slate400,
                            cursorColor = CyanBright
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("project_name_input")
                    )

                    OutlinedTextField(
                        value = descriptionInput,
                        onValueChange = {
                            descriptionInput = it
                            showSavedBanner = false
                        },
                        label = { Text(stringResource(R.string.project_description_label)) },
                        placeholder = { Text(stringResource(R.string.project_description_hint), color = Slate600) },
                        minLines = 2,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanBright,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = CyanBright,
                            unfocusedLabelColor = Slate400,
                            cursorColor = CyanBright
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("project_description_input")
                    )

                    ExposedDropdownMenuBox(
                        expanded = statusMenuExpanded,
                        onExpandedChange = { statusMenuExpanded = !statusMenuExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val selectedStatusColor = projectStatusColor(statusInput)
                        OutlinedTextField(
                            value = statusInput.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.project_status_label)) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(selectedStatusColor)
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusMenuExpanded)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanBright,
                                unfocusedBorderColor = Slate700,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = CyanBright,
                                unfocusedLabelColor = Slate400,
                                focusedTrailingIconColor = CyanBright,
                                unfocusedTrailingIconColor = Slate400
                            ),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("project_status_dropdown")
                        )

                        ExposedDropdownMenu(
                            expanded = statusMenuExpanded,
                            onDismissRequest = { statusMenuExpanded = false },
                            containerColor = Slate850
                        ) {
                            ProjectStatus.entries.forEach { statusOption ->
                                val optionColor = projectStatusColor(statusOption)
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(optionColor)
                                            )
                                            Text(
                                                text = statusOption.displayName,
                                                color = if (statusOption == statusInput) CyanBright else Color.White,
                                                fontWeight = if (statusOption == statusInput) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    },
                                    trailingIcon = if (statusOption == statusInput) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = CyanBright,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    onClick = {
                                        statusInput = statusOption
                                        statusMenuExpanded = false
                                        showSavedBanner = false
                                    },
                                    modifier = Modifier.testTag("project_status_option_${statusOption.name}")
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showSavedBanner) {
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Saved",
                                    tint = EmeraldLight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Saved '${blueprint.project.name}' (${blueprint.project.status}) to local data model.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EmeraldLight,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (hasUnsavedChanges) {
                            OutlinedButton(
                                onClick = {
                                    nameInput = blueprint.project.name
                                    descriptionInput = blueprint.project.description
                                    statusInput = ProjectStatus.fromValue(blueprint.project.status)
                                    focusManager.clearFocus()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate200),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Slate700),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("reset_project_button")
                            ) {
                                Text(stringResource(R.string.reset_project_action))
                            }
                        }

                        Button(
                            onClick = {
                                if (isNamePatternValid) {
                                    viewModel.saveProjectDetails(
                                        name = trimmedName,
                                        description = descriptionInput,
                                        status = statusInput.displayName
                                    )
                                    focusManager.clearFocus()
                                    showSavedBanner = true
                                }
                            },
                            enabled = isNamePatternValid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanBright,
                                contentColor = Slate950,
                                disabledContainerColor = Slate800,
                                disabledContentColor = Slate400
                            ),
                            modifier = Modifier
                                .weight(1.5f)
                                .heightIn(min = 48.dp)
                                .testTag("save_project_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.save_project_action),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "Modules",
                    value = "${blueprint.modules.size}",
                    subtitle = "Deterministic Pipeline",
                    icon = Icons.Default.Layers,
                    accentColor = CyanBright,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    title = "Outputs",
                    value = "${if (blueprint.outputs.github) "GH" else ""}${if (blueprint.outputs.github && blueprint.outputs.notion) " + " else ""}${if (blueprint.outputs.notion) "Notion" else ""}".ifEmpty { "None" },
                    subtitle = "Automated Sync",
                    icon = Icons.Default.CloudSync,
                    accentColor = VioletBright,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    title = "Schema",
                    value = if (validationResult.isValid) "Pass" else "Fail",
                    subtitle = "v1 Specification",
                    icon = if (validationResult.isValid) Icons.Default.CheckCircle else Icons.Default.Error,
                    accentColor = if (validationResult.isValid) EmeraldLight else RoseError,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Dependency DAG Preview
        item {
            DependencyGraphView(
                projectNode = astNode,
                executionPlan = executionPlan
            )
        }

        // Saved Local Projects
        item {
            SavedProjectsList(
                projects = savedBlueprints,
                activeProjectName = blueprint.project.name,
                onSelectProject = { viewModel.loadBlueprint(it) },
                onDeleteProject = { viewModel.deleteSavedBlueprint(it) },
                maxListHeight = 320.dp
            )
        }

        // Tech Stack Architecture
        item {
            Surface(
                color = Slate900,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate800),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Target Tech Stack",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Configured in YAML",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate400
                        )
                    }

                    val stackEntries = blueprint.stack.toMap().entries.toList()
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        stackEntries.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { (key, value) ->
                                    Surface(
                                        color = Slate850,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Slate400
                                            )
                                            Text(
                                                text = value,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = CyanBright
                                            )
                                        }
                                    }
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Slate900,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate800),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Slate400,
                fontSize = 11.sp
            )
        }
    }
}
