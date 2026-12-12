import sys
from itertools import combinations

# sys.stdin = open("input.txt", encoding="utf-8")
input = sys.stdin.readline

N,M = map(int, input().split())
board = [list(map(int, input().split())) for _ in range(N)]

empties = []
viruses = []

answer = 0

for n in range(N):
    for m in range(M):
        if board[n][m] == 0:
            empties.append([n,m])
        elif board[n][m] == 2:
            viruses.append([n,m])

dx = [0,1,0,-1]
dy = [1,0,-1,0]

def dfs(n,m,temp):
    for i in range(4):
        nx = n + dx[i]
        ny = m + dy[i]
        if 0<=nx<N and 0<=ny<M and temp[nx][ny]== 0:
            temp[nx][ny] = 2
            dfs(nx,ny,temp)

for comb in combinations(empties, 3):
    temp = [row[:] for row in board]
    for r,c in comb:
        temp[r][c] = 1
    for r,c in viruses:
        dfs(r,c,temp)
    
    safe = sum(row.count(0) for row in temp)
    answer = max(answer, safe)

print(answer)
