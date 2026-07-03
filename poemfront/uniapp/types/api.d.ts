export interface User {
  id: string
  phone: string
  nickname: string
  avatar: string
  signature: string
  level: number
  score: number
  experience: number
  totalPoems: number
  totalBattles: number
  winRate: number
  province: string
  city: string
  district: string
  createdAt: number
  updatedAt: number
}

export interface Poetry {
  id: string
  title: string
  author: string
  dynasty: string
  content: string
  type: string
  tags: string[]
  difficulty: number
  readCount: number
  likeCount: number
  collectCount: number
  createdAt: number
}

export interface Question {
  id: string
  type: 'choice' | 'fill' | 'judge'
  content: string
  options?: string[]
  answer: string
  explanation: string
  difficulty: number
  poetryId?: string
  createdAt: number
}

export interface GameRoom {
  id: string
  type: 'feihualing'
  keyword: string
  players: Player[]
  status: 'waiting' | 'playing' | 'ended'
  maxPlayers: number
  createdAt: number
  startedAt?: number
}

export interface Player {
  id: string
  userId: string
  nickname: string
  avatar: string
  score: number
  isReady: boolean
  isOnline: boolean
}

export interface LevelResult {
  id: string
  userId: string
  level: number
  score: number
  correctCount: number
  totalCount: number
  duration: number
  questions: QuestionResult[]
  createdAt: number
}

export interface QuestionResult {
  questionId: string
  userAnswer: string
  isCorrect: boolean
  timeSpent: number
}

export interface SocialPost {
  id: string
  userId: string
  nickname: string
  avatar: string
  type: 'text' | 'image' | 'audio' | 'video'
  content: string
  images?: string[]
  audioUrl?: string
  duration?: number
  tags: string[]
  likeCount: number
  commentCount: number
  shareCount: number
  isLiked: boolean
  status: 'pending' | 'approved' | 'rejected'
  createdAt: number
}

export interface Comment {
  id: string
  postId: string
  userId: string
  nickname: string
  avatar: string
  content: string
  replyTo?: string
  likeCount: number
  isLiked: boolean
  createdAt: number
}

export interface Contest {
  id: string
  title: string
  description: string
  type: 'selection' | 'semi' | 'final'
  startAt: number
  endAt: number
  signupStartAt: number
  signupEndAt: number
  status: 'upcoming' | 'signing' | 'ongoing' | 'ended'
  participantCount: number
  prize: string
  createdAt: number
}

export interface ContestSignup {
  id: string
  contestId: string
  userId: string
  realName: string
  idCard: string
  phone: string
  status: 'pending' | 'approved' | 'rejected'
  createdAt: number
}

export interface City {
  id: string
  name: string
  province: string
  lat: number
  lng: number
  poems: Poetry[]
  challengeStatus: 'available' | 'challenging' | 'conquered'
  conquerorTeam?: string
  defenseBonus: number
}

export interface Team {
  id: string
  name: string
  avatar: string
  leaderId: string
  members: TeamMember[]
  conqueredCities: string[]
  score: number
  createdAt: number
}

export interface TeamMember {
  userId: string
  nickname: string
  avatar: string
  role: 'leader' | 'member'
  joinedAt: number
}

export interface Notification {
  id: string
  type: 'like' | 'comment' | 'follow' | 'system' | 'contest'
  userId: string
  targetId?: string
  content: string
  isRead: boolean
  createdAt: number
}

export interface ScoreRecord {
  id: string
  userId: string
  type: 'earn' | 'spend'
  amount: number
  reason: string
  balance: number
  createdAt: number
}

export interface StudyPlan {
  id: string
  userId: string
  title: string
  description: string
  days: number
  poemsPerDay: number
  reminderTime: string
  status: 'active' | 'completed' | 'paused'
  progress: number
  createdAt: number
  updatedAt: number
}

export interface APIResponse<T = any> {
  code: number
  message: string
  data: T
}

export interface PageResponse<T = any> {
  list: T[]
  total: number
  page: number
  size: number
}