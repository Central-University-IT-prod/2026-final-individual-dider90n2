package com.mvnh.feature.applications.api

import com.mvnh.core.navigation.NavigableGraph
import com.mvnh.core.navigation.NavigableRoute
import kotlinx.serialization.Serializable

@Serializable
data object ApplicationsGraph : NavigableGraph

@Serializable
data object ApplicationsRoute : NavigableRoute
