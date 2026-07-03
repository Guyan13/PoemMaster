import { defineStore } from 'pinia'
import { ref } from 'vue'

export const usePageModuleStore = defineStore('pageModule', () => {
  const pages = ref({
    home: { expandedIds: [], drawerOpen: false },
    level: { expandedIds: [], drawerOpen: false },
    profile: { expandedIds: [], drawerOpen: false }
  })

  const getState = (pageId) => {
    if (!pages.value[pageId]) {
      pages.value[pageId] = { expandedIds: [], drawerOpen: false }
    }
    return pages.value[pageId]
  }

  const isExpanded = (pageId, moduleId) => {
    return getState(pageId).expandedIds.includes(moduleId)
  }

  const toggleFold = (pageId, moduleId) => {
    const state = getState(pageId)
    const idx = state.expandedIds.indexOf(moduleId)
    if (idx >= 0) state.expandedIds.splice(idx, 1)
    else state.expandedIds.push(moduleId)
  }

  const openDrawer = (pageId) => {
    getState(pageId).drawerOpen = true
  }

  const closeDrawer = (pageId) => {
    getState(pageId).drawerOpen = false
  }

  const isDrawerOpen = (pageId) => {
    return getState(pageId).drawerOpen
  }

  return { pages, isExpanded, toggleFold, openDrawer, closeDrawer, isDrawerOpen }
})
