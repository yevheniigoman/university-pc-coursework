<script setup>
import IndexingSection from '@/components/IndexingSection.vue';
import SearchSection from '@/components/SearchSection.vue';
</script>

<template>
  <header>
    <h1>Пошукова система</h1>
  </header>
  <aside>
    <IndexingSection class="indexing" />
  </aside>
  <main>
    <SearchSection class="search" />
  </main>
</template>

<style scoped>
  header {
    grid-area: head;
    height: 4rem;
    display: flex;
    justify-content: center;
    align-items: center;
    border-bottom: 1px solid darkgrey;
  }
  
  aside {
    grid-area: indexing;
    border-right: 1px solid darkgrey;
  }

  main {
    grid-area: search;
  }
</style>
