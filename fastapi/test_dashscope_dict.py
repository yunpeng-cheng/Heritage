#!/usr/bin/env python3
"""
测试 DashScope API 字典式访问
"""

import os
from dotenv import load_dotenv
import dashscope

load_dotenv()

api_key = os.getenv("DASHSCOPE_API_KEY")

if not api_key or api_key == "your_dashscope_api_key_here":
    print("Error: DashScope API Key not configured")
    exit(1)

dashscope.api_key = api_key

print("Testing DashScope API with dict access...")

try:
    response = dashscope.Generation.call(
        model="qwen-plus",
        messages=[
            {"role": "user", "content": "Hello"}
        ],
        temperature=0.3,
        max_tokens=512
    )
    
    print(f"Status code: {response.status_code}")
    print(f"Response keys: {list(response.keys())}")
    
    if 'output' in response:
        output = response['output']
        print(f"Output keys: {list(output.keys())}")
        
        if 'choices' in output:
            choices = output['choices']
            print(f"Choices type: {type(choices)}")
            print(f"Choices length: {len(choices)}")
            
            if choices:
                choice = choices[0]
                print(f"Choice keys: {list(choice.keys())}")
                
                if 'message' in choice:
                    message = choice['message']
                    print(f"Message keys: {list(message.keys())}")
                    
                    if 'content' in message:
                        content = message['content'][:50]
                        print(f"Content (first 50 chars): {content}")
                    else:
                        print("No content key in message")
                else:
                    print("No message key in choice")
            else:
                print("Choices is empty")
        else:
            print("No choices key in output")
    else:
        print("No output key in response")
    
    print("\nAPI call completed!")
    
except Exception as e:
    print(f"\nAPI call failed: {e}")
    import traceback
    traceback.print_exc()