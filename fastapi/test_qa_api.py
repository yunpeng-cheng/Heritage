#!/usr/bin/env python3
"""
测试 AI 问答 API
"""

import requests
import json

url = "http://localhost:8000/api/ai/qa"

test_questions = [
    "梅山剪纸的历史起源是什么？",
    "景德镇瓷器有哪些主要品类？",
    "苗族银饰有什么文化内涵？"
]

for question in test_questions:
    print(f"\n{'='*50}")
    print(f"问题: {question}")
    print('='*50)
    
    payload = {"question": question}
    
    try:
        response = requests.post(url, json=payload)
        response.encoding = 'utf-8'
        
        if response.status_code == 200:
            result = response.json()
            
            if result.get('success'):
                answer = result.get('answer', '')
                print(f"\n回答: {answer[:500]}..." if len(answer) > 500 else f"\n回答: {answer}")
                
                sources = result.get('sources', [])
                if sources:
                    print(f"\n参考来源 ({len(sources)}个):")
                    for i, source in enumerate(sources, 1):
                        print(f"\n来源{i}:")
                        print(f"  文件: {source.get('metadata', {}).get('source', '未知')}")
                        print(f"  内容: {source.get('content', '')[:100]}...")
            else:
                print(f"失败: {result.get('error')}")
        else:
            print(f"请求失败，状态码: {response.status_code}")
            
    except Exception as e:
        print(f"请求异常: {e}")

print("\n测试完成！")