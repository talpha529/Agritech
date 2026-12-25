import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { AdministrationLayout } from './administration-layout';

describe('AdministrationLayout', () => {
  let component: AdministrationLayout;
  let fixture: ComponentFixture<AdministrationLayout>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdministrationLayout],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(AdministrationLayout);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
