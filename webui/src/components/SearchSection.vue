<script setup>
import { ref } from 'vue';

const query = ref('');

/**
 * @typedef {Object} SearchResult
 * @property {number} id
 * @property {string} name
 */
/**
 * @typedef {Object} SearchResponse
 * @property {number} amount
 * @property {SearchResult[]} results
 */
/**
 * @type {import('vue').Ref<SearchResponse | null>}
 */
const searchResults = ref(null);

async function search() {
  const body = {
    query: query.value
  };

  try {
    const response = await fetch('http://localhost:8080/api/search', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(body)
    });

    if (!response.ok) {
      console.log(response.status);
      return;
    }

    const data = await response.json();
    searchResults.value = data;
  } catch (error) {
    console.log(error.message);
    return;
  }
}
</script>

<template>
  <section>
    <div>
      <form @submit.prevent="search">
        <div class="form-control">
          <div class="search-input">
            <input
              type="search"
              name="query"
              v-model="query"
              placeholder="Введіть слово для пошуку" />
          </div>
          <div class="search-btn">
            <button :disabled="query.trim().length === 0">Пошук</button>
          </div>
        </div>
      </form>
    </div>
    <template v-if="searchResults == null">
    </template>
    <template v-else-if="searchResults.amount == 0">
      <div>Результатів не знайдено.</div>
    </template>
    <template v-else>
      <div>
        <h3>Знайдено {{ searchResults.amount }} документів</h3>
      </div>
      <div>
        <template v-for="res in searchResults.results">
          <article>
            <div>
              <span>id: {{ res.id }}</span>, <span>документ: {{ res.name }}</span>
            </div>
          </article>
        </template>
      </div>
    </template>
  </section>
</template>

<style scoped>
  section {
    padding: 1rem;
  }

  .form-control {
    display: flex;
    align-items: stretch;
    gap: 0.5rem;

    .search-input {
      flex: 1 1 100%;

      input {
        width: 100%;
        padding-inline: 0.75rem;
        padding-block: 0.375rem;
        border: 1px solid darkgrey;
        border-radius: 0.25rem;
        font-size: 1rem;
      }
    }

    .search-btn {
      button {
        height: 100%;
      }
    }
  }
</style>