import { createStore } from 'vuex'

export default createStore({
  state: {
    todos: [],
    loading: false,
    error: null
  },
  mutations: {
    SET_TODOS(state, todos) {
      state.todos = todos
    },
    SET_LOADING(state, loading) {
      state.loading = loading
    },
    SET_ERROR(state, error) {
      state.error = error
    },
    ADD_TODO(state, todo) {
      state.todos.push(todo)
    },
    UPDATE_TODO(state, updatedTodo) {
      const index = state.todos.findIndex(t => t.id === updatedTodo.id)
      if (index !== -1) {
        state.todos.splice(index, 1, updatedTodo)
      }
    },
    DELETE_TODO(state, todoId) {
      state.todos = state.todos.filter(t => t.id !== todoId)
    }
  },
  actions: {
    async fetchTodos({ commit }) {
      commit('SET_LOADING', true)
      commit('SET_ERROR', null)
      
      try {
        const response = await this.$axios.get('/todos')
        commit('SET_TODOS', response.data)
      } catch (error) {
        commit('SET_ERROR', error.message)
        console.error('Failed to fetch todos:', error)
      } finally {
        commit('SET_LOADING', false)
      }
    },
    
    async createTodo({ commit }, todo) {
      try {
        const response = await this.$axios.post('/todos', todo)
        commit('ADD_TODO', response.data)
        return response.data
      } catch (error) {
        console.error('Failed to create todo:', error)
        throw error
      }
    },
    
    async updateTodo({ commit }, { id, todo }) {
      try {
        const response = await this.$axios.put(`/todos/${id}`, todo)
        commit('UPDATE_TODO', response.data)
        return response.data
      } catch (error) {
        console.error('Failed to update todo:', error)
        throw error
      }
    },
    
    async deleteTodo({ commit }, id) {
      try {
        await this.$axios.delete(`/todos/${id}`)
        commit('DELETE_TODO', id)
      } catch (error) {
        console.error('Failed to delete todo:', error)
        throw error
      }
    }
  },
  getters: {
    allTodos: state => state.todos,
    activeTodos: state => state.todos.filter(t => !t.completed),
    completedTodos: state => state.todos.filter(t => t.completed),
    isLoading: state => state.loading,
    hasError: state => state.error !== null,
    errorMessage: state => state.error
  }
})
