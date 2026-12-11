package com.upper.trading.presentation.features.country.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.upper.trading.R
import com.upper.trading.presentation.components.shimmer.Shimmer
import com.upper.trading.presentation.features.country.CountryBottomSheetDefaults
import com.upper.trading.presentation.features.country.CountryBottomSheetStyle

@Composable
internal fun SearchCountryBar(
    searchQueryState: TextFieldState = rememberTextFieldState(),
    modifier: Modifier = Modifier,
    style: CountryBottomSheetStyle = CountryBottomSheetDefaults.style,
    isLoading: Boolean = false,
) {
    var isFocused by remember { mutableStateOf(false) }
    val searchQuery = searchQueryState.text.toString()

    Shimmer(
        isLoading = isLoading,
        shape = OutlinedTextFieldDefaults.roundedShape,
        placeholderModifier = Modifier.fillMaxWidth().height(OutlinedTextFieldDefaults.MinHeight),
        modifier = modifier.fillMaxWidth().heightIn(min = OutlinedTextFieldDefaults.MinHeight),
    ) {
        OutlinedTextField(
            state = searchQueryState,
            placeholder = {
                Text(
                    text = stringResource(R.string.search_country_or_dial_code),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    modifier = Modifier.size(style.searchIconSize)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty() && isFocused) {
                    IconButton(onClick = {
                        searchQueryState.clearText()
                    } ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Clear",
                            modifier = Modifier.size(style.clearIconSize)
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            shape = OutlinedTextFieldDefaults.roundedShape,
            lineLimits = TextFieldLineLimits.SingleLine,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                cursorColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
        )
    }
}
