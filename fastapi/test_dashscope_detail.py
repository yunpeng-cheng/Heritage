#!/usr/bin/env python3
"""
详细测试 DashScope API 响应结构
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

print("Testing DashScope API with detailed response inspection...")

try:
    response = dashscope.Generation.call(
        model="qwen-plus",
        messages=[
            {"role": "user", "content": "Hello, who are you?"}
        ],
        temperature=0.3,
        max_tokens=512
    )
    
    print(f"\nStatus code: {response.status_code}")
    print(f"Response type: {type(response)}")
    print(f"Response attributes: {dir(response)}")
    
    if hasattr(response, 'output'):
        print(f"\nOutput: {response.output}")
        print(f"Output type: {type(response.output)}")
        print(f"Output attributes: {dir(response.output)}")
        
        if hasattr(response.output, 'choices'):
            print(f"\nChoices: {response.output.choices}")
            print(f"Choices type: {type(response.output.choices)}")
            
            if response.output.choices:
                print(f"Choices length: {len(response.output.choices)}")
                choice = response.output.choices[0]
                print(f"\nFirst choice: {choice}")
                print(f"Choice type: {type(choice)}")
                print(f"Choice attributes: {dir(choice)}")
                
                if hasattr(choice, 'message'):
                    print(f"\nMessage: {choice.message}")
                    print(f"Message type: {type(choice.message)}")
                    print(f"Message attributes: {dir(choice.message)}")
                    
                    if hasattr(choice.message, 'content'):
                        print(f"\nContent: {choice.message.content}")
                    else:
                        print("\nNo content attribute in message")
                else:
                    print("\nNo message attribute in choice")
            else:
                print("\nChoices is empty")
        else:
            print("\nNo choices attribute in output")
    else:
        print("\nNo output attribute in response")
    
    print("\nAPI call completed!")
    
except Exception as e:
    print(f"\nAPI call failed: {e}")
    import traceback
    traceback.print_exc()