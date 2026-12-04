<script setup>
import { ref } from 'vue';
import { useWebSocket } from '@vueuse/core';

const isIndexing = ref(false);
const threads = ref(1);
const progress = ref(0);

/**
 * @typedef {Object} Stats
 * @property {number} documents
 * @property {number} buildTime
 * @property {number} threads
 */
/** 
 * @type {import('vue').Ref<Stats | null>}
*/
const stats = ref(null);

async function startIndexing() {
  const body = { threads: threads.value };
  try {
    const response = await fetch('http://localhost:8080/api/index', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(body)
    })
    if (!response.ok) {
      console.log(response.status);
    }
  } catch (error) {
    console.log(error.message);
  }

  isIndexing.value = true;

  const { close } = useWebSocket('ws://localhost:8080/progress', {
    async onMessage(ws, event) {
      progress.value = parseInt(event.data);
      if (progress.value >= 100) {
        close();
        isIndexing.value = false;
        progress.value = 0;

        try {
          const response = await fetch('http://localhost:8080/api/stats');
          if (!response.ok) {
            console.log(response.status);
          }
          const json = await response.json();
          stats.value = {
            documents: json.documents,
            buildTime: json.buildTime,
            threads: json.threads
          };
        } catch (error) {
          console.log(error.message);
        }
      }
    }
  })
}
</script>

<template>
  <section>
    <form @submit.prevent="startIndexing">
      <div>
        <div>
          <label for="threads">К-сть потоків:</label>
        </div>
        <div>
          <input
            type="number"
            id="threads"
            name="threads"
            min="1"
            max="24"
            v-model.number="threads" />
        </div>
      </div>
      <div>
        <button
          type="submit"
          id="start-indexing-btn"
          class="px-3 py-2 border rounded-sm bg-green-600">
          Виконати індексацію
        </button>
      </div>
    </form>
    <template v-if="isIndexing">
      <div>
        <input
          type="range"
          name="progress"
          min="0"
          max="100"
          :value="progress" />
      </div>
    </template>
    <template v-if="stats != null && !isIndexing">
      <div>
        <div>Статистика:</div>
        <div>
          <div>К-сть документів: {{ stats.documents }}</div>
          <div>Час побудови: {{ stats.buildTime }} мс</div>
          <div>К-сть потоків: {{ stats.threads }}</div>
        </div>
      </div>
    </template>
  </section>  
</template>

<style scoped>
  input[name="threads"] {
    padding-inline: 0.75rem;
    padding-block: 0.25rem;
    border: 1px solid darkgrey;
    border-radius: 0.25rem;
  }

  #start-indexing-btn {
    padding-inline: 1rem;
    padding-block: 0.375rem;
    border: none;
    border-radius: 0.25rem;
    color: white;
    background-color: hsl(150, 63%, 39%);

    &:hover {
      background-color: hsl(150, 63%, 34%);
    }
  }
</style>