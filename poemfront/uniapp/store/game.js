import { defineStore } from 'pinia'
import { ref } from 'vue'
import { createGameRoom, joinRoom, getRoomDetail, submitPoem, readyRoom } from '../services/game'

export const useGameStore = defineStore('game', () => {
  const currentRoom = ref(null)
  const currentKeyword = ref('')
  const isPlaying = ref(false)
  const myScore = ref(0)
  const opponentScore = ref(0)
  const round = ref(0)
  const timeLeft = ref(30)

  const createRoom = async (keyword) => {
    const result = await createGameRoom(keyword)
    currentRoom.value = result
    currentKeyword.value = keyword
    return result
  }

  const joinRoomById = async (roomId) => {
    const result = await joinRoom(roomId)
    currentRoom.value = result
    currentKeyword.value = result.keyword
    return result
  }

  const getRoom = async (roomId) => {
    const result = await getRoomDetail(roomId)
    currentRoom.value = result
    return result
  }

  const setReady = async () => {
    if (currentRoom.value) {
      await readyRoom(currentRoom.value.id)
    }
  }

  const submitAnswer = async (content) => {
    if (!currentRoom.value) return
    const result = await submitPoem(currentRoom.value.id, content)
    if (result.isCorrect) {
      myScore.value += 10
    }
    return result
  }

  const startGame = () => {
    isPlaying.value = true
    round.value = 1
    timeLeft.value = 30
    myScore.value = 0
    opponentScore.value = 0
  }

  const endGame = () => {
    isPlaying.value = false
    currentRoom.value = null
    currentKeyword.value = ''
    round.value = 0
    timeLeft.value = 30
  }

  const updateTimeLeft = (time) => {
    timeLeft.value = time
  }

  const updateRound = (num) => {
    round.value = num
  }

  return {
    currentRoom,
    currentKeyword,
    isPlaying,
    myScore,
    opponentScore,
    round,
    timeLeft,
    createRoom,
    joinRoomById,
    getRoom,
    setReady,
    submitAnswer,
    startGame,
    endGame,
    updateTimeLeft,
    updateRound
  }
})