#!/usr/bin/env python3
"""
测试 DashScope API
"""

import os
import sys
from dotenv import load_dotenv
import dashscope

load_dotenv()

api_key = os.getenv("DASHSCOPE_API_KEY")

if not api_key or api_key == "your_dashscope_api_key_here":
    print("Error: DashScope API Key not configured")
    exit(1)

dashscope.api_key = api_key

print("Testing DashScope API...")
print(f"API Key: {api_key[:10]}...")

try:
    response = dashscope.Generation.call(
        model="qwen-plus",
        messages=[
            {"role": "user", "content": "Hello"}
        ],
        temperature=0.3,
        max_tokens=512
    )
    
    print(f"\nStatus code: {response.status_code}")
    
    if response.status_code == 200:
        print("\nResponse received successfully!")
        
        if response.output and response.output.choices:
            choice = response.output.choices[0]
            if choice.message and choice.message.content:
                content = choice.message.content[:100]
                print(f"Content (first 100 chars): {content}")
    
    print("\nAPI call successful!")
    
except Exception as e:
    print(f"\nAPI call failed: {e}")
    import traceback
    traceback.print_exc()