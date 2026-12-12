import sys

from itertools import combinations

input = sys.stdin.readline

N,M = map(int, input().split())

board = [list(map(int, input().split())) for _ in range(N)]

# 2차원 배열로 좌표 저장, 거기서 M개의 조합을 만들고 치킨거리 계산

houses = []
chickens = []

for r in range(N):
    for c in range(N):
        if board[r][c]==1:
            houses.append([r,c])
        elif board[r][c]==2:
            chickens.append([r,c])

answer = float('inf')

for comb in combinations(chickens,M):
    dist = 0
    for h in houses:
        c_dist = float('inf')
        for c in comb:
            d = abs(c[0]-h[0]) + abs(c[1]-h[1])
            if c_dist > d:
                c_dist = d
        dist += c_dist
    answer = min(answer, dist)

print(answer)
